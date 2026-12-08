# 架构说明：六边形架构 / 端口-适配器（Hexagonal / Ports & Adapters）

> 分支：`refactor/hexagonal`
> 建议阅读顺序：`package-by-feature` → `ddd-layered` → **`hexagonal`（本分支）**

---

## 1. 一句话说清它解决什么

前两个分支解决的是「代码怎么组织」和「依赖方向怎么摆」。六边形架构解决的是更彻底的一个问题：

> **能不能让业务代码完全不知道框架、数据库、缓存、消息队列的存在？**

在这个分支里，答案是**能**，而且有可验证的证据：

```bash
# 核心包下没有任何框架 import，也没有任何框架注解
grep -rn "^import lombok\|^import org.springframework\|^import com.baomidou\|^import org.redisson" \
     src/main/java/com/hmdp/core/
# → 空

grep -rnE "^\s*@(Data|Service|Component|Repository|Autowired|Resource|TableName|PostConstruct)" \
     src/main/java/com/hmdp/core/
# → 空
```

更进一步，核心的秒杀逻辑**可以在没有 Redis / MySQL / RabbitMQ 的情况下完整跑通单元测试**：

```bash
mvn test -Dtest=SeckillServiceTest
# Tests run: 5, Failures: 0, Errors: 0
```

这就是六边形架构的核心卖点，而且它是**可验证的**，不是口号。

---

## 2. 结构：一个中心，两种适配器

```
                    ┌─────────────────────────────────┐
                    │        adapter/inbound          │
                    │  Web Controller  ·  MQ Consumer │
                    │  （外部世界 → 核心）             │
                    └───────────────┬─────────────────┘
                                    │ 调用
                                    ▼
        ┌───────────────────────────────────────────────┐
        │                  core                          │
        │                                                │
        │   user/  shop/  blog/  follow/  voucher/       │
        │   seckill/        ← 实体、聚合根、用例服务      │
        │                                                │
        │   port/           ← 出站端口（接口）            │
        │     SeckillStockPort                           │
        │     OrderEventPublisher                        │
        │     TokenStorePort / CachePort / LikePort ...  │
        │                                                │
        │   ★ 零框架依赖，纯 Java                        │
        └───────────────────────────────────────────────┘
                                    ▲ 实现
                                    │
                    ┌───────────────┴─────────────────┐
                    │        adapter/outbound         │
                    │  MySQL · Redis · RabbitMQ · 文件 │
                    │  （核心 → 外部世界）             │
                    └─────────────────────────────────┘

                    ┌─────────────────────────────────┐
                    │        adapter/config           │
                    │  把 core 的 POJO 装配成 Bean    │
                    └─────────────────────────────────┘
```

**依赖方向**：`adapter → core`，永远单向。core 不知道 adapter 存在。

---

## 3. 端口（Port）到底是什么

这是六边形架构唯一需要真正理解的概念。看代码最直观。

### 3.1 核心声明「我需要什么」

```java
// core/port/SeckillStockPort.java
public interface SeckillStockPort {
    SeckillCheckResult checkAndDeduct(Long voucherId, Long userId, Long orderId);
    void preloadIfAbsent(Long voucherId, int stock);
}
```

就这 8 行。核心说：**"我需要一个能原子校验并扣减库存的东西，别的我不管。"**

### 3.2 适配器提供「怎么做」

```java
// adapter/outbound/cache/RedisSeckillStockAdapter.java
@Component
public class RedisSeckillStockAdapter implements SeckillStockPort {
    private final StringRedisTemplate redis;

    @Override
    public SeckillCheckResult checkAndDeduct(Long voucherId, Long userId, Long orderId) {
        Long result = redis.execute(SECKILL_SCRIPT, Collections.emptyList(), ...);
        return SeckillCheckResult.fromCode(result == null ? -1 : result.intValue());
    }
}
```

Redis、Lua 脚本、`StringRedisTemplate`——全部锁在这个适配器里。

### 3.3 核心的用法

```java
// core/seckill/SeckillService.java
public class SeckillService {
    private final SeckillStockPort seckillStockPort;   // ← 只有接口

    public Long seckill(Long voucherId, Long userId) {
        SeckillCheckResult result = seckillStockPort.checkAndDeduct(voucherId, userId, orderId);
        ...
    }
}
```

**`SeckillService` 里搜不到 `Redis` 这个词。** 但它确实在用 Redis + Lua 做原子扣减。

---

## 4. 同一端口，多个实现 —— 这是六边形最大的价值

`SeckillStockPort` 在本项目里有**两个**实现：

| 实现 | 位置 | 用途 | 是否注册为 Bean |
|---|---|---|---|
| `RedisSeckillStockAdapter` | `adapter/outbound/cache` | 生产：Redis + Lua 原子扣减 | ✅ `@Component` |
| `InMemorySeckillStockAdapter` | `adapter/outbound/cache` | 测试：纯内存，零依赖 | ❌ 无注解 |

第二个实现是**故意不注册的**。它的存在只为一件事：证明核心可以脱离基础设施运行。

```java
// src/test/java/com/hmdp/core/SeckillServiceTest.java
// 没有 @SpringBootTest，没有 Redis，没有 MySQL，没有 RabbitMQ
class SeckillServiceTest {

    @BeforeEach
    void setUp() {
        stockPort = new InMemorySeckillStockAdapter();
        eventPublisher = new LoggingOrderEventPublisher();
        // 固定时钟，可以模拟"活动已结束"
        ClockPort clock = () -> LocalDateTime.of(2026, 1, 1, 12, 0);

        seckillService = new SeckillService(
                stockPort, eventPublisher, voucherRepository, idGen, clock);
    }

    @Test
    void seckill_outOfStock() {
        seckillService.seckill(1L, 100L);
        seckillService.seckill(1L, 200L);

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> seckillService.seckill(1L, 300L));
        assertEquals("库存不足", ex.getMessage());
    }
}
```

**对比另外两个分支**：同样的测试必须 `@SpringBootTest` 启动容器、连上 Redis 才能跑。这就是可测试性的真实差距。

`OrderEventPublisher` 同理，有 `RabbitOrderEventPublisher`（生产）和 `LoggingOrderEventPublisher`（测试/本地调试）。

---

## 5. 为什么核心连 Lombok 都不用

这是一个容易被忽略但很关键的细节。

`com.hmdp.core.*` 下所有实体都是**手写 getter/setter**，一个 `@Data` 都没有。

原因：

1. **Lombok 是编译期注解处理器。** 它虽然不产生运行期依赖，但会让「核心能否脱离框架编译」这个验证变得不纯粹。
2. **核心应该能在最朴素的环境里编译。** 假设将来要把 core 抽成一个独立 jar，给别的项目用——那个项目可能不用 Lombok。
3. **手写 getter/setter 让「核心有多大」变得诚实。** 一堆 `@Data` 会让人低估核心的体量。

代价是核心层的代码看起来"啰嗦"。这是**有意的取舍**：用啰嗦换绝对纯净。

---

## 6. 装配问题：核心没有 `@Service`，怎么进 Spring？

这是个非常实际的问题。核心类没有 `@Service`，Spring 扫描不到它们。

答案是 `adapter/config/CoreBeanConfig`：

```java
@Configuration
public class CoreBeanConfig {

    @Bean
    public SeckillService seckillService(SeckillStockPort seckillStockPort,
                                         OrderEventPublisher orderEventPublisher,
                                         SeckillVoucherRepository seckillVoucherRepository,
                                         IdGeneratorPort idGenerator,
                                         ClockPort clockPort) {
        return new SeckillService(seckillStockPort, orderEventPublisher,
                seckillVoucherRepository, idGenerator, clockPort);
    }
    // ... 其它 5 个用例服务同理
}
```

**这一步是六边形架构的"显式代价"。** 你必须手工把核心对象接进 DI 容器，而不能靠注解自动发现。

好处是：装配关系一目了然，全在这一个文件里。如果哪天不用 Spring 了，删掉 `adapter/` 整个目录，`core/` 照样编译、照样能跑。

---

## 7. 端口清单：这个项目抽象了哪些东西

| 端口 | 生产实现 | 测试/替代实现 | 抽象的理由 |
|---|---|---|---|
| `SeckillStockPort` | Redis + Lua | `InMemory` | 秒杀规则可脱离 Redis 测试 |
| `OrderEventPublisher` | RabbitMQ | `Logging` | 换 Kafka 零成本 |
| `TokenStorePort` | Redis Hash | 可换 JWT 无状态 | 登录态存储可替换 |
| `VerificationCodePort` | Redis | 可换短信服务商 | 验证码来源可替换 |
| `CheckInPort` | Redis BitMap | 可换 DB | 签到存储可替换 |
| `CachePort` | Redis | 可换 Caffeine | 缓存实现可替换 |
| `LikePort` | Redis ZSet | 可换 DB | 点赞存储可替换 |
| `FeedPort` | Redis ZSet | 可换 DB | 收件箱可替换 |
| `FollowGraphPort` | Redis Set | 可换 DB | 关注图可替换 |
| `ShopGeoPort` | Redis GEO | 可换 PostGIS | 地理查询可替换 |
| `IdGeneratorPort` | Redis 自增 | 可换雪花算法 | ID 策略可替换 |
| `ClockPort` | `LocalDateTime.now()` | **固定时间** | 时间相关规则可测试 |
| `ImageStoragePort` | 本地磁盘 | 可换 OSS/S3 | 存储位置可替换 |
| `PasswordHasherPort` | MD5 + 盐 | 可换 BCrypt | 哈希算法可升级 |

**注意 `ClockPort`**——这是最容易被忽视但最有用的一个。原代码里：

```java
LocalDateTime now = LocalDateTime.now();   // 写死在业务逻辑里
if (voucher.getBeginTime() != null && now.isBefore(voucher.getBeginTime())) {
    return Result.fail("秒杀尚未开始");
}
```

这样的代码**无法测试"活动已结束"这个分支**——除非你真的等到活动结束。抽出 `ClockPort` 后，测试里注入固定时间即可。

---

## 8. 这个架构的代价（很重要）

六边形架构的代价是**三个分支里最大的**，必须诚实说明：

| 代价 | 具体表现 |
|---|---|
| **类数量爆炸** | 14 个端口 + 14 个生产适配器 + 若干测试适配器 |
| **间接层最深** | 一次查询：Controller → Service → Repository 端口 → Adapter → Mapper |
| **必须手写装配** | 核心没有 `@Service`，要维护 `CoreBeanConfig` |
| **核心不能直接用 Lombok** | 手写大量 getter/setter |
| **团队门槛最高** | 不理解端口/适配器概念的人会写出"为了抽象而抽象"的代码 |
| **过度抽象的陷阱** | 如果某个端口只有一种实现且永远不会变，那这个端口就是纯负担 |

**最后一条最关键。** 六边形架构最常见的失败模式是：**给所有东西都抽端口，结果得到一个全是接口、没有实现的代码库。**

判断标准应该是：**这个依赖是否真的可能被替换？** 
- 会被替换（换中间件、要单测）→ 抽端口
- 不会替换（比如 `Math.max`）→ 不要抽

本项目里 `SeckillStockPort` 值得抽（要单测、可能要换实现）；但如果你给 `RegexUtils` 也抽个端口，那就是过度设计。

---

## 9. 三种架构的横向对比

| 维度 | package-by-feature | ddd-layered | hexagonal |
|---|---|---|---|
| **核心问题** | 代码找不到 | 业务逻辑被技术污染 | 业务逻辑无法脱离框架 |
| **包结构** | 按功能模块 | 按 DDD 四层 | 核心 + 两种适配器 |
| **领域层依赖框架？** | 是（MyBatis 注解） | 否 | 否，且连 Lombok 都不用 |
| **能否脱离 DB 测试？** | 否 | 部分（端口部分可以） | **完全能** |
| **类数量** | 76 | ~110 | ~130 |
| **跳转层数** | 1-2 | 3-4 | 4-5 |
| **上手成本** | 低 | 中 | 高 |
| **重构风险** | 极低 | 中 | 高 |
| **适合场景** | 中小单体、快速迭代 | 复杂业务域、长期维护 | 需要强隔离、多端复用核心 |

**没有"最好的架构"，只有"匹配当前约束的架构"。**

对这个项目（黑马点评）来说：
- 它是个**教学项目**，`package-by-feature` 的性价比最高
- 秒杀链路**确实复杂**，值得用 DDD 或六边形单独处理
- 但把整个项目都套六边形，对一个 CRUD 占了 70% 的系统来说是浪费

**真实世界的做法通常是混合的**：核心域（秒杀、订单）用六边形/DDD，支撑域（店铺、分类）用简单分层。

---

## 10. 如何验证

```bash
git checkout refactor/hexagonal

# 1. 编译
mvn clean compile -DskipTests

# 2. 核心纯净性（本分支最重要的验证）
grep -rn "^import lombok\|^import org.springframework\|^import com.baomidou\|^import org.redisson" \
     src/main/java/com/hmdp/core/
# 期望：空

grep -rnE "^\s*@(Data|Service|Component|Repository|Autowired|Resource|TableName|PostConstruct)" \
     src/main/java/com/hmdp/core/
# 期望：空

# 3. 依赖方向
grep -rn "import com.hmdp.adapter" src/main/java/com/hmdp/core/
# 期望：空

# 4. 核心可脱离基础设施测试（需要 MySQL/Redis 都关掉）
mvn test -Dtest=SeckillServiceTest
# 期望：Tests run: 5, Failures: 0, Errors: 0
```

第 4 条是本分支的核心价值所在——**它证明了业务逻辑真的不依赖基础设施**。

> 构建注意：项目锁定 Spring Boot 2.3.12 + Java 8，请用 **JDK 8** 编译。
