# 架构学习地图

这个仓库用**同一个项目（黑马点评）**，在三个分支上实现了三种不同风格的架构。
目的不是比较优劣，而是让你**亲手对照**：同一份业务代码，换一种架构会变成什么样。

---

## 分支一览

| 分支 | 架构风格 | 一句话概括 | 核心解决的问题 |
|---|---|---|---|
| `master` | 按技术层分包 | 原始代码，作为对照基线 | —— |
| [`refactor/package-by-feature`](../../tree/refactor/package-by-feature) | 按功能分包 | 每个功能模块自带完整分层 | **代码找不到** |
| [`refactor/modular-monolith`](../../tree/refactor/modular-monolith) | 模块化单体 + 强制边界 | api/internal 分离，越界即构建失败 | **边界靠约定，没人守得住** |
| [`refactor/ddd-layered`](../../tree/refactor/ddd-layered) | DDD 四层 + 聚合根 | 领域模型承载业务规则，依赖倒置 | **业务逻辑被技术污染** |
| [`refactor/hexagonal`](../../tree/refactor/hexagonal) | 六边形 / 端口-适配器 | 核心零框架依赖，外围全部可替换 | **业务逻辑无法脱离框架运行** |

每个分支根目录下都有 `docs/architecture/*.md` 详细说明。

---

## 建议的学习路径

```
1. 先看 master
   └─ 理解「按技术层分包」长什么样，以及它的痛点
        ↓
2. refactor/package-by-feature
   └─ 只动目录结构，零业务改动
   └─ 体会「按什么切」这件事，以及它的隐性成本（配置分散）
        ↓
2.5 refactor/modular-monolith
   └─ 在按功能分包之上，补上「边界怎么守」
   └─ 体会：目录不是边界，能被测试强制的才是边界
        ↓
3. refactor/ddd-layered
   └─ 引入聚合根、仓储、端口
   └─ 体会「依赖方向」为什么重要
        ↓
4. refactor/hexagonal
   └─ 核心完全剥离框架
   └─ 体会「可替换性」和「可测试性」的真实价值
```

**不要跳步。** 每一步都是在解决上一步暴露出的问题。直接看六边形架构，你只会觉得"绕"，看不出它为什么值得。

---

## 快速对照：同一件事，三种写法

以「秒杀下单」为例。

### master / package-by-feature

```java
@Service
public class VoucherOrderServiceImpl extends ServiceImpl<VoucherOrderMapper, VoucherOrder> {

    @Resource
    private StringRedisTemplate stringRedisTemplate;   // 直接依赖 Redis

    @Resource
    private RabbitTemplate rabbitTemplate;             // 直接依赖 MQ

    public Result seckillVoucher(Long voucherId) {
        // 校验时间窗 + 执行 Lua + 判断返回值 + 造订单 + 发消息，全在这一个方法里
        Long result = stringRedisTemplate.execute(SECKILL_SCRIPT, ...);
        VoucherOrder order = new VoucherOrder();
        order.setId(orderId);
        rabbitTemplate.convertAndSend(X_EXCHANGE, QUEUE_A_BINDING_KEY, order);
        return Result.ok(orderId);
    }
}
```

**问题**：业务规则、Redis 命令、MQ 发送混在一起，无法单独测试。

### ddd-layered

```java
@Service
public class SeckillAppService {

    private final SeckillStockPort seckillStockPort;       // ← 端口，不知道是 Redis
    private final OrderEventPublisher orderEventPublisher; // ← 端口，不知道是 MQ

    public Long seckill(Long voucherId) {
        checkTimeWindow(voucherId);
        Long orderId = redisIdWorker.nextId("order");

        SeckillCheckResult result = seckillStockPort.checkAndDeduct(voucherId, userId, orderId);
        if (!result.isSuccess()) {
            throw new BizException(result.getMessage());
        }

        VoucherOrder order = VoucherOrder.create(orderId, userId, voucherId);  // 聚合根保证不变式
        orderEventPublisher.publish(order);
        return orderId;
    }
}
```

**改进**：业务规则下沉到 `VoucherOrder.create()`，技术细节隔离在适配器里。
**不足**：应用层仍然是 Spring 的 `@Service`，仍然需要启动容器才能测。

### hexagonal

```java
// core/seckill/SeckillService.java —— 注意：没有 @Service
public class SeckillService {

    private final SeckillStockPort seckillStockPort;
    private final OrderEventPublisher orderEventPublisher;
    private final ClockPort clock;              // ← 时间也是端口，可注入固定时间

    public Long seckill(Long voucherId, Long userId) {
        checkTimeWindow(voucherId);
        Long orderId = idGenerator.nextId("order");

        SeckillCheckResult result = seckillStockPort.checkAndDeduct(voucherId, userId, orderId);
        if (!result.isSuccess()) {
            throw new IllegalStateException(result.getMessage());
        }

        VoucherOrder order = VoucherOrder.create(orderId, userId, voucherId);
        orderEventPublisher.publish(order);
        return orderId;
    }
}
```

**改进**：核心是纯 POJO，可以直接 `new` 出来测。

```java
// 测试里这样用 —— 不需要 Spring，不需要 Redis
SeckillService svc = new SeckillService(
        new InMemorySeckillStockAdapter(),   // 内存实现
        new LoggingOrderEventPublisher(),    // 日志实现
        stubRepo,
        idGen,
        () -> LocalDateTime.of(2026, 1, 1, 12, 0));  // 固定时间
```

**这是唯一一个能证明"业务逻辑真的不依赖基础设施"的分支。**

---

## 量化对比

| 指标 | master | package-by-feature | modular-monolith | ddd-layered | hexagonal |
|---|---|---|---|---|---|
| Java 文件数 | 73 | 73 | 85 | 99 | 111 |
| 含 .java 的目录数 | 11 | 45 | 57 | 29 | 19 |
| 引入 Lombok 的文件数 | 22 | 22 | 22 | 32 | 20 |
| 跳转层数（一次查询） | 2 | 2 | 2 | 4 | 5 |
| 领域层是否有框架注解 | 是 | 是 | 是 | 否 | 否 |
| 能否脱离 DB/Redis 测试核心 | 否 | 否 | 否 | 部分 | **完全能** |
| 边界是否被自动强制 | 否 | 否 | **是（ArchUnit）** | 否 | 否 |
| Spring Bean 数 | ~55 | ~55 | 36 | 50 | 57 |
| 新增功能需改的扫描配置 | 1 处 | 3 处 | 3 处 | 2 处 | 2 处 |

> 以上为实际统计值（`find` + `grep` 实测），非估算。
> 注意 `package-by-feature` 的目录数最多（45）——这是"每个功能模块都带自己的分层目录"的必然结果。

---

## 三个架构的「一句话代价」

- **package-by-feature**：包不是模块，编译器不拦跨模块依赖，循环依赖照样编译通过。
- **modular-monolith**：api 一旦膨胀就退化成"两个大包"；且约束依赖测试存在，删掉测试就失效。
- **ddd-layered**：如果领域对象还是贫血的，这套分层只是增加了跳转层数。
- **hexagonal**：最容易过度抽象——给所有东西抽端口，最后得到一个全是接口的代码库。

---

## 怎么选

| 你的情况 | 建议 |
|---|---|
| 中小型项目、团队 2-5 人、业务以 CRUD 为主 | `package-by-feature` |
| 业务规则复杂（状态机、多实体协作）、项目周期长 | `ddd-layered` |
| 需要多端复用核心、强隔离中间件、要求高可测性 | `hexagonal` |
| 核心域复杂 + 支撑域简单 | **混合**：核心域 DDD/六边形，支撑域简单分层 |

**真实项目几乎都是混合的。** 把这个项目整体套六边形，对一个 70% 是 CRUD 的系统来说是浪费——但秒杀那一条链路确实值得。

---

## 构建说明

项目锁定 **Spring Boot 2.3.12 + Java 8**。

```bash
# 必须用 JDK 8 编译（JDK 17+ 会因为 Lombok 注解处理不兼容而失败）
export JAVA_HOME=/path/to/jdk8
mvn clean compile -DskipTests
```

切换分支后建议先 `mvn clean`，避免上一个分支的编译产物干扰。

---

## 各分支详细文档

- [`package-by-feature.md`](./package-by-feature.md) — 按功能分包
- [`ddd-layered.md`](./ddd-layered.md) — DDD 四层 + 聚合根
- [`hexagonal.md`](./hexagonal.md) — 六边形 / 端口-适配器

> `modular-monolith` 分支的详细文档在该分支的
> [`docs/architecture/modular-monolith.md`](../../blob/refactor/modular-monolith/docs/architecture/modular-monolith.md)
