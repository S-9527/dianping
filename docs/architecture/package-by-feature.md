# 架构说明：按功能分包（Package by Feature）

> 分支：`refactor/package-by-feature`
> 基线：`master`（原始代码，按技术层分包）

---

## 1. 这个架构解决什么问题

原来的目录长这样：

```
com.hmdp
├── controller/     ← 所有 Controller 挤在一起
├── service/        ← 所有接口
│   └── impl/       ← 所有实现
├── mapper/         ← 所有 Mapper
├── entity/         ← 所有实体
├── dto/
├── config/
├── interceptor/
├── listener/
└── utils/
```

这叫 **按技术层分包（package by layer）**。它的特点是：**同一个功能的所有代码，散落在 6~8 个不同的目录里。**

举个例子，你想搞清楚"秒杀下单"是怎么跑的，得同时打开：

- `controller/VoucherOrderController.java`
- `service/IVoucherOrderService.java`
- `service/impl/VoucherOrderServiceImpl.java`
- `mapper/VoucherOrderMapper.java`
- `entity/VoucherOrder.java`
- `entity/SeckillVoucher.java`
- `listener/SeckillVoucherListener.java`
- `config/QueueConfig.java`
- `resources/seckill.lua`

**9 个文件、7 个目录。** 而 `service/impl/` 里躺着 10 个毫不相干的实现类，`controller/` 里躺着 9 个不相干的控制器。

这就是按技术层分包的代价：**功能内聚性为零，改动半径极大。**

---

## 2. 改成了什么样

```
com.hmdp
├── HmDianPingApplication.java
│
├── auth/                       登录态与鉴权
│   ├── context/UserHolder.java
│   ├── interceptor/LoginInterceptor.java
│   ├── interceptor/RefreshTokenInterceptor.java
│   └── config/MvcConfig.java
│
├── user/                       用户与签到
│   ├── controller/UserController.java
│   ├── service/{IUserService, IUserInfoService}
│   ├── service/impl/{UserServiceImpl, UserInfoServiceImpl}
│   ├── mapper/{UserMapper, UserInfoMapper}
│   ├── entity/{User, UserInfo}
│   └── dto/{LoginFormDTO, UserDTO}
│
├── shop/                       商铺
│   ├── controller/{ShopController, ShopTypeController}
│   ├── service/...
│   ├── mapper/...
│   └── entity/{Shop, ShopType}
│
├── blog/                       笔记 / 点赞 / Feed 流 / 上传
│   ├── controller/{BlogController, BlogCommentsController, UploadController}
│   ├── service/...
│   ├── mapper/...
│   ├── entity/{Blog, BlogComments}
│   └── dto/ScrollResult.java
│
├── follow/                     关注
│   └── controller / service / mapper / entity
│
├── voucher/                    优惠券
│   └── controller / service / mapper / entity
│
├── seckill/                    秒杀下单（独立成模块）
│   ├── controller/VoucherOrderController.java
│   ├── service/impl/VoucherOrderServiceImpl.java
│   ├── listener/SeckillVoucherListener.java
│   ├── config/QueueConfig.java
│   ├── mapper/VoucherOrderMapper.java
│   └── entity/VoucherOrder.java
│
└── common/                     跨模块共享
    ├── result/Result.java
    ├── constant/{RedisConstants, SystemConstants, RegexPatterns}
    ├── util/{RegexUtils, PasswordEncoder}
    ├── redis/{CacheClient, RedisData, RedisIdWorker}
    ├── lock/{ILock, SimpleRedisLock}
    ├── exception/WebExceptionAdvice.java
    └── config/{MybatisConfig, RedissonConfig}
```

现在要理解"秒杀下单"，只需要看 **`seckill/` 一个目录**。

---

## 3. 几个值得注意的设计判断

### 3.1 `seckill` 为什么从 `voucher` 里拆出来？

原代码里，秒杀相关的类是分散的：`VoucherOrder` 在 entity、`SeckillVoucher` 也在 entity、监听器在 listener、队列配置在 config。

按功能分包时有个判断：**秒杀到底算 `voucher` 的一部分，还是独立模块？**

这里选择了独立。理由是：

- 秒杀有自己完整的技术栈（Redis + Lua 脚本 + RabbitMQ + 死信队列 + 异步落库）
- 秒杀是整个项目里**唯一**的异步链路，它的失败模式、一致性语义和同步的优惠券查询完全不同
- 如果塞进 `voucher`，`voucher` 目录会同时包含"简单的 CRUD 查询"和"高并发异步下单"，内聚性反而下降

**这就是架构判断的本质：不是"有没有关系"，而是"变更的频率和原因是否一致"。** 优惠券的查询逻辑变更和秒杀的下单链路变更是两件独立的事，它们应该分开。

### 3.2 `SeckillVoucher` 实体留在了 `voucher` 包

`SeckillVoucher`（秒杀券库存表）在概念上属于秒杀，但它被 `VoucherServiceImpl.addSeckillVoucher()` 直接写入，是**优惠券创建流程的一部分**。

所以它留在了 `voucher/entity/`，而 `seckill/` 通过 `import com.hmdp.voucher.entity.SeckillVoucher` 引用它。

这里体现的原则：**实体归属看的是"谁拥有它的生命周期"，不是"谁读它"。** 秒杀券库存是在创建优惠券时诞生的，voucher 是它的 owner。

代价是 `seckill` 依赖 `voucher`，模块间产生了耦合。这是**有意为之的取舍**——比强行拆开导致一个实体被复制两份要好。

### 3.3 `common` 是"垃圾桶"吗？

`common` 包很容易变成什么都往里扔的垃圾桶。这里设了一道界线：

**只有被 3 个以上功能模块使用的代码，才能进 `common`。**

按这个标准检查：

| 类 | 使用方 | 是否合格 |
|---|---|---|
| `Result` | 所有模块 | ✅ |
| `RedisConstants` | shop/blog/follow/user/voucher/seckill | ✅ |
| `CacheClient` | shop（缓存）、可复用 | ✅ |
| `UserHolder` | 几乎所有需要当前用户的模块 | ⚠️ 见下 |
| `SystemConstants` | shop/blog | ✅ |
| `PasswordEncoder` | 当前无人使用（死代码） | ❌ 但它是个通用工具，先保留 |

**`UserHolder` 是个特殊案例**：它被广泛使用，但它的语义是"当前登录用户"，属于**鉴权**概念而不是"通用工具"。所以它被放进了 `auth/context/`，而不是 `common/`。

这引出一个重要观点：**`common` 的划分标准不是"被用得多"，而是"概念上属于谁"。** 被用得多但语义明确属于某个领域的，应该归到那个领域。

### 3.4 `MapperScan` 和 `type-aliases-package` 的连带修改

这是按功能分包**必须付出的配置成本**：

```java
// 原来一行搞定
@MapperScan("com.hmdp.mapper")

// 现在必须显式列出
@MapperScan({
    "com.hmdp.user.mapper",
    "com.hmdp.shop.mapper",
    "com.hmdp.blog.mapper",
    "com.hmdp.follow.mapper",
    "com.hmdp.voucher.mapper",
    "com.hmdp.seckill.mapper"
})
```

`application.yaml` 里的 `type-aliases-package` 同理。

**这个成本说明了按功能分包的一个真实缺陷：它会破坏"约定优于配置"的扫描机制。** 技术层分包之所以流行，部分原因就是它让 `@MapperScan("com.hmdp.mapper")` 这种通配扫描天然成立。

新增一个功能模块时，你必须记得回来改这两处配置。**这是按功能分包的隐性成本，很容易在团队里被遗忘。**

---

## 4. 这个架构的真实优缺点

### 优点

| 优点 | 具体表现 |
|---|---|
| **功能内聚** | 改秒杀只动 `seckill/`，代码评审时一眼能看出影响范围 |
| **新人上手快** | "我想看关注功能" → 打开 `follow/`，不用满仓库找 |
| **边界可见** | 模块间的 `import` 就是依赖关系图，`seckill` 依赖 `voucher` 一眼可见 |
| **为拆分铺路** | 每个功能包天然是未来微服务/模块化单体的候选边界 |
| **减少合并冲突** | 两人分别做 blog 和 shop，几乎不会改到同一个目录 |

### 缺点

| 缺点 | 具体表现 |
|---|---|
| **配置分散** | 新增模块要改 `@MapperScan`、`type-aliases-package` |
| **跨模块复用变难** | 想复用 `UserServiceImpl` 的某个方法，得跨包引用，包依赖变复杂 |
| **共享代码无家可归** | 一个类被 2 个模块用，放哪都别扭，容易演变成 `common` 膨胀 |
| **没有强制边界** | Java 包级别没有访问控制，`seckill` 可以直接 new `voucher` 的内部类，编译器不拦 |
| **循环依赖难发现** | `voucher` 依赖 `seckill`、`seckill` 又依赖 `voucher`，编译期完全合法 |

最后两条是关键：**Java 的包（package）只是一个命名空间，不是模块边界。** 它提供的是"组织"，不是"约束"。

---

## 5. 什么时候该用这个架构

**适合：**

- 中小型单体应用（10~50 个功能点）
- 团队 2~10 人，按功能分工
- 业务领域边界清晰，但还没复杂到需要 DDD 的程度
- 作为**迈向模块化单体或微服务的第一步**

**不适合：**

- 代码量很小（< 5000 行）——技术层分包反而更简单
- 领域模型极其复杂，需要聚合根/值对象/领域事件来表达——这时候需要 DDD 分层
- 需要严格的可替换性（换数据库、换消息队列不改业务代码）——需要六边形架构
- 多人同时改同一个功能（按功能分包帮不上忙，那是 Git 分支策略的问题）

---

## 6. 和另外两个分支的关系

这个分支是**最轻量的重构**：只动了目录结构和配置，**零业务逻辑改动**。

- `refactor/ddd-layered` —— 在功能分包的基础上，进一步引入领域模型（聚合根、值对象、领域服务）和依赖倒置
- `refactor/hexagonal` —— 把 domain 完全隔离，Redis/MySQL/RabbitMQ 全部变成可替换的 adapter

**建议的阅读顺序**：先看这个分支（理解"按什么切"），再看 DDD（理解"切完之后层与层的关系"），最后看六边形（理解"为什么业务代码可以不知道数据库存在"）。

---

## 7. 如何验证这个分支

```bash
git checkout refactor/package-by-feature
mvn -DskipTests compile      # 编译通过
mvn -DskipTests test-compile # 测试代码也通过
```

> 注意：项目原 `pom.xml` 锁定 Spring Boot 2.3.12 + Java 8。用 JDK 17+ 编译会因为 Lombok 与新版 JDK 的注解处理不兼容而失败，请使用 **JDK 8** 构建。
