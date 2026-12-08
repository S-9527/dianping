# 架构说明：DDD 分层 + 聚合根

> 分支：`refactor/ddd-layered`
> 前置阅读：`refactor/package-by-feature`（按功能分包）

---

## 1. 为什么按功能分包还不够

按功能分包解决了"代码找不到"的问题，但没有解决**依赖方向**的问题。

在那个分支里，`seckill/service/impl/VoucherOrderServiceImpl` 里是这样写的：

```java
@Resource
private StringRedisTemplate stringRedisTemplate;

@Resource
private RabbitTemplate rabbitTemplate;

// 直接读 Lua 脚本、直接发消息
stringRedisTemplate.execute(SECKILL_SCRIPT, ...);
rabbitTemplate.convertAndSend(X_EXCHANGE, QUEUE_A_BINDING_KEY, order);
```

问题在于：**业务逻辑和中间件绑死了。**

- 想换掉 Redis？要改业务代码
- 想单测"库存不足"这个分支？必须先起一个 Redis
- 想知道"下单"这件事的业务规则？得在 Redis 命令和 RabbitMQ 发送之间去找

DDD 分层要解决的就是这件事：**让业务逻辑独立于技术实现，并且让依赖方向单向指向领域层。**

---

## 2. 四层结构与依赖方向

```
┌─────────────────────────────────────────────┐
│  interfaces（接口层 / 用户接口）              │
│  Controller、Interceptor、DTO 转换            │
└───────────────────┬─────────────────────────┘
                    │ 依赖
                    ▼
┌─────────────────────────────────────────────┐
│  application（应用层）                        │
│  编排用例：加载聚合 → 调领域行为 → 持久化      │
│  AppService                                  │
└───────────────────┬─────────────────────────┘
                    │ 依赖
                    ▼
┌─────────────────────────────────────────────┐
│  domain（领域层）★ 核心                       │
│  聚合根、实体、值对象、领域服务、仓储接口      │
│  不依赖 Spring / MyBatis / Redis 任何东西     │
└───────────────────▲─────────────────────────┘
                    │ 实现（依赖倒置）
┌───────────────────┴─────────────────────────┐
│  infrastructure（基础设施层）                 │
│  仓储实现、PO、Assembler、Redis/MQ 适配器      │
└─────────────────────────────────────────────┘
```

**关键：箭头方向。** 编译期依赖永远指向 `domain`。

`infrastructure` 依赖 `domain`（因为它要实现 domain 定义的接口），而不是 domain 依赖 infrastructure。这就是**依赖倒置原则（DIP）**。

---

## 3. 领域层到底放什么

### 3.1 聚合根不只是 getter/setter

这是 DDD 最容易做错的地方。很多人把原来的 `entity` 改个名字叫"领域对象"，加个 `@Data`，就以为完成了。

真正的聚合根要**守住不变式（invariant）**。看 `VoucherOrder`：

```java
public static VoucherOrder create(Long orderId, Long userId, Long voucherId) {
    if (orderId == null)   throw new IllegalArgumentException("订单号不能为空");
    if (userId == null)    throw new IllegalArgumentException("下单用户不能为空");
    if (voucherId == null) throw new IllegalArgumentException("优惠券不能为空");
    VoucherOrder order = new VoucherOrder();
    order.setId(orderId);
    order.setUserId(userId);
    order.setVoucherId(voucherId);
    order.setStatus(STATUS_UNPAID);   // 新订单必然是未支付
    order.setCreateTime(LocalDateTime.now());
    return order;
}

public void pay(Integer payType) {
    if (status == null || status != STATUS_UNPAID) {
        throw new IllegalStateException("只有未支付的订单才能支付，当前状态: " + status);
    }
    this.payType = payType;
    this.status = STATUS_PAID;
    this.payTime = LocalDateTime.now();
}
```

对比原来在 `VoucherOrderServiceImpl` 里：

```java
VoucherOrder order = new VoucherOrder();
order.setId(orderId);
order.setUserId(userId);
order.setVoucherId(voucherId);
// 状态呢？时间呢？谁都可以漏设
```

**区别在于：原来"订单必须处于合法状态"是一条口头约定，现在它是编译期和运行期都强制执行的规则。**

`pay()` 方法里的状态机校验，如果写在 Service 里，迟早会有人在新加的支付入口里漏掉。写进聚合根，就再也漏不掉了。

### 3.2 仓储接口（Repository）

```java
// domain/user/UserRepository.java —— 在领域层
public interface UserRepository {
    Optional<User> findById(Long id);
    Optional<User> findByPhone(String phone);
    void save(User user);
    void update(User user);
    List<User> findAllByIds(List<Long> ids);
}
```

注意它长什么样：

- 返回 `Optional`，而不是 `null`
- 参数和返回值都是**领域对象**，没有 PO
- 没有 `selectOne`、`insert` 这种 SQL 味道的方法名
- **完全不知道数据库的存在**

实现放在 `infrastructure/persistence/UserRepositoryImpl.java`：

```java
@Repository
public class UserRepositoryImpl implements UserRepository {
    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(assembler.toDomain(userMapper.selectById(id)));
    }
}
```

### 3.3 端口（Port）—— 领域层如何声明"我需要一个能力"

秒杀需要"原子校验并扣减库存"。在领域层，这个能力被抽象成一个接口：

```java
// domain/seckill/SeckillStockPort.java
public interface SeckillStockPort {
    SeckillCheckResult checkAndDeduct(Long voucherId, Long userId, Long orderId);
    void preloadIfAbsent(Long voucherId, int stock);
}
```

领域层完全不知道它是 Redis + Lua 实现的。实现在 `infrastructure/cache/RedisSeckillStockAdapter.java`。

同理，发消息也被抽象成 `OrderEventPublisher` 端口，由 `RabbitOrderEventPublisher` 实现。

**这就是为什么六边形架构（下一个分支）几乎是从这里自然生长出来的——DDD 的端口概念和六边形的端口是同一个东西。**

---

## 4. PO 与领域对象为什么要分开

这是 DDD 落地时最容易被质疑的一步："多写一堆 PO 和 Assembler，不是吃饱了撑的吗？"

对比一下：

```java
// 原来的 entity/Blog.java —— 一个类干三件事
@TableName("tb_blog")        // ① 映射数据库表
public class Blog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String title;
    @TableField(exist = false)
    private String name;      // ② 展示字段，不属于这张表
    @TableField(exist = false)
    private Boolean isLike;   // ③ 查询时的临时状态
}
```

问题：

1. **表结构一变，业务模型跟着变。** 加个索引字段、改个列名，业务代码要跟着改。
2. **展示字段混进实体。** `name`、`isLike` 是给前端看的，不是 Blog 的状态。
3. **无法表达业务行为。** 加了 `@TableName` 的类，你很难再往里面写"发布笔记"这种业务方法——它会变得既不是 PO 也不是领域对象。

分开之后：

| 类 | 职责 | 特征 |
|---|---|---|
| `domain/blog/Blog.java` | 业务概念 | 无框架注解，有 `publish()` 工厂方法 |
| `infrastructure/persistence/po/BlogPO.java` | 数据库映射 | 有 `@TableName`，只有字段 |
| `infrastructure/persistence/assembler/BlogAssembler.java` | 两者转换 | 唯一的转换点 |

**代价**：多了一层转换，代码量增加约 30%。

**收益**：领域模型可以独立演化。比如将来 Blog 要加"审核状态"这个业务概念，而数据库暂时不改，领域对象可以先有，PO 后加。

---

## 5. 应用层在做什么（和不做什么）

`SeckillAppService.seckill()` 是整个项目最值得读的一段：

```java
public Long seckill(Long voucherId) {
    checkTimeWindow(voucherId);                                  // 1. 业务前置校验
    Long userId = CurrentUser.requireUserId();
    Long orderId = redisIdWorker.nextId("order");                // 2. 生成订单号

    SeckillCheckResult result =
        seckillStockPort.checkAndDeduct(voucherId, userId, orderId);  // 3. 调端口
    if (!result.isSuccess()) {
        throw new BizException(result.getMessage());
    }

    VoucherOrder order = VoucherOrder.create(orderId, userId, voucherId); // 4. 造聚合根
    orderEventPublisher.publish(order);                          // 5. 发布事件
    return orderId;
}
```

它做了 5 件事，**没有一件是"业务规则"**：

- 业务规则在 `VoucherOrder.create()`（订单必须完整）和 `checkTimeWindow()`（时间窗约束）
- 技术细节在 `RedisSeckillStockAdapter`（Lua 脚本）和 `RabbitOrderEventPublisher`（RabbitMQ）
- 应用层只负责**编排顺序**

这就是应用层的正确定位：**它是用例的剧本，不是业务规则的仓库，也不是技术细节的实现者。**

对比原来的 `VoucherOrderServiceImpl`，那个类同时做了：校验时间窗 + 执行 Lua + 判断返回值 + 构造订单 + 发消息 + 异常处理。**六件事挤在一个方法里，任何一件改动都要碰它。**

---

## 6. 这个架构的代价

诚实地说，DDD 分层不是免费的：

| 代价 | 具体表现 |
|---|---|
| **代码量增加** | PO + Assembler + Repository 接口 + 实现，一个实体要 4 个类 |
| **间接层过多** | 看一个查询要跳 4 次：Controller → AppService → Repository → Mapper |
| **学习曲线** | 团队成员必须理解聚合根、仓储、端口这些概念，否则会写成"贫血模型 + 一堆包装类" |
| **简单 CRUD 被过度设计** | 像 `BlogCommentsController` 这种只有空壳的类，套 DDD 纯属浪费 |
| **事务边界变模糊** | 事务原来在 Service 上加 `@Transactional`，现在要判断加在应用层还是仓储层 |

**最重要的风险：如果领域对象还是贫血的（只有 getter/setter），那这套分层就只是增加了跳转层数，一点好处都没有。** 这是 DDD 落地失败最常见的原因。

---

## 7. 什么时候该用

**适合：**

- 业务规则确实复杂（状态机、多实体协作、复杂校验）
- 项目周期长（> 1 年），需要长期维护
- 领域专家可参与，能一起梳理聚合边界
- 需要隔离技术变化（可能要换数据库/中间件）
- 团队有能力理解并坚持 DDD

**不适合：**

- 以 CRUD 为主的管理后台
- 短期项目、原型
- 团队没有 DDD 经验且无人指导（大概率退化成贫血模型 + 过度分层）
- 业务简单但流量大（那是性能问题，不是架构问题）

**对这个项目而言**：秒杀链路确实值得 DDD（有状态机、有异步一致性、有并发约束）；但 `BlogComments`、`ShopType` 这种纯查询，DDD 是负担。**真实项目里通常是混合的——核心域用 DDD，支撑域用简单 CRUD。**

---

## 8. 如何验证

```bash
git checkout refactor/ddd-layered
mvn clean compile -DskipTests        # 编译通过
mvn -DskipTests test-compile         # 测试通过
```

**依赖方向自检**（这是本分支的核心价值，建议亲手跑一遍）：

```bash
# 1. domain 层不应该 import 任何 Spring / MyBatis / Redis
grep -rn "import org.springframework\|import com.baomidou\|import redis" \
     src/main/java/com/hmdp/domain/

# 期望输出：为空（domain 完全纯净）

# 2. infrastructure 应该依赖 domain
grep -rn "import com.hmdp.domain" src/main/java/com/hmdp/infrastructure/ | wc -l

# 期望：有输出（说明是 infrastructure 实现 domain 接口）

# 3. domain 不应该依赖 infrastructure
grep -rn "import com.hmdp.infrastructure" src/main/java/com/hmdp/domain/

# 期望输出：为空
```

第 1 条和第 3 条如果为空，说明依赖倒置做对了。

> 构建注意：项目锁定 Spring Boot 2.3.12 + Java 8，请用 **JDK 8** 编译。
