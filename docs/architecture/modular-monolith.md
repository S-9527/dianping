# 架构说明：模块化单体（Modular Monolith）+ 强制边界

> 分支：`refactor/modular-monolith`
> 前置阅读：`refactor/package-by-feature`
> 参考：Spring Modulith、`macrozheng/mall`

---

## 1. 这个分支补的是什么缺口

`package-by-feature` 分支把代码按功能分到了不同目录。但它有个致命弱点：

> **包（package）只是一个命名空间，不是模块边界。**

在 Java 里，`com.hmdp.seckill` 可以直接 `import com.hmdp.voucher.internal.mapper.VoucherMapper`，
**编译器不会拦你，也没有任何测试会拦你。**

结果就是：目录看起来是分模块的，实际上是一锅粥——只要有人图快，边界立刻就破了，
而且**没有任何机制会发现**。

这个分支把「目录组织」升级为「**受约束的模块**」：

```
package-by-feature:  代码放在不同目录   （靠人自觉）
modular-monolith:    代码放在不同目录 + 边界由测试强制（越界即构建失败）
```

---

## 2. 结构：api / internal 二分

每个业务模块被拆成两个包：

```
com.hmdp
├── user/
│   ├── api/                      ← 对外公开，其他模块可以依赖
│   │   ├── entity/User.java
│   │   ├── entity/UserInfo.java
│   │   ├── dto/UserDTO.java
│   │   ├── dto/LoginFormDTO.java
│   │   ├── service/IUserService.java
│   │   ├── service/IUserInfoService.java
│   │   └── package-info.java     ← 声明模块契约
│   └── internal/                 ← 模块私有，其他模块禁止依赖
│       ├── controller/UserController.java
│       ├── mapper/UserMapper.java
│       ├── service/impl/UserServiceImpl.java
│       └── package-info.java
│
├── shop/      api/ + internal/
├── blog/      api/ + internal/
├── follow/    api/ + internal/
├── voucher/   api/ + internal/
├── seckill/   api/ + internal/
│
├── auth/        登录态（横切基础设施，保持扁平）
└── common/      通用能力（横切基础设施，保持扁平）
```

### api 与 internal 的划分依据

**不是凭感觉分的，而是按真实的跨模块引用分析出来的。**

实测依赖：

```
blog    -> follow, user
follow  -> user
seckill -> voucher
user    -> （无）
shop    -> （无）
voucher -> （无）
```

据此，被其他模块 import 过的类进 `api/`，其余进 `internal/`：

| 模块 | api 内容 | internal 内容 |
|---|---|---|
| user | User, UserInfo, UserDTO, LoginFormDTO, IUserService, IUserInfoService | UserController, Mapper, ServiceImpl |
| shop | Shop, ShopType, IShopService, IShopTypeService | 同上 |
| blog | Blog, BlogComments, ScrollResult, IBlogService, IBlogCommentsService | 同上 |
| follow | Follow, IFollowService | 同上 |
| voucher | Voucher, SeckillVoucher, IVoucherService, ISeckillVoucherService | 同上 |
| seckill | VoucherOrder, IVoucherOrderService, QueueConfig | 同上 |

**规律**：`entity` / `dto` / `service` 接口 → api；`controller` / `mapper` / `service.impl` → internal。

这条规律本身也写进了测试（见第 4 节）。

---

## 3. package-info.java：把契约写进代码

每个 `api` 和 `internal` 包都有 `package-info.java`，这不是装饰，是**可读的契约声明**。

`user/api/package-info.java`：

```java
/**
 * 用户模块 —— 公开 API。
 *
 * 本包及其子包是 user 模块对外暴露的契约，其他模块可以依赖。
 *
 * 公开类型：
 *   {@link com.hmdp.user.api.entity.User}
 *   {@link com.hmdp.user.api.dto.UserDTO}
 *   {@link com.hmdp.user.api.service.IUserService}
 *
 * 注意：user.internal 下的任何类型都不属于公开契约，
 * 其他模块不得引用。此约束由 ModularityTest 强制校验，违反将导致构建失败。
 */
package com.hmdp.user.api;
```

好处：新人打开这个包，第一眼就知道"我能用什么、不能碰什么"，不用去问人。

---

## 4. 核心：让边界违规导致构建失败

这是本分支最重要的部分。用 **ArchUnit** 在测试里强制校验。

> 为什么不用 Spring Modulith？
> Modulith 要求 Spring Boot 3 + Java 17，而本项目锁定 Boot 2.3.12 + Java 8。
> ArchUnit 1.0.1 的字节码目标是 Java 8（major version 52），可以无缝接入，
> 且能表达同样的约束。思路是相通的。

### 7 条强制规则

```java
// 1. 模块的 internal 不得被其他模块引用
noClasses().that().resideOutsideOfPackage("com.hmdp.user..")
    .should().dependOnClassesThat().resideInAPackage("com.hmdp.user.internal..")

// 2. api 不得反向依赖自己的 internal（契约不能被实现绑死）
noClasses().that().resideInAPackage("com.hmdp.user.api..")
    .should().dependOnClassesThat().resideInAPackage("com.hmdp.user.internal..")

// 3. Controller 必须在 internal 里
classes().that().haveSimpleNameEndingWith("Controller")
    .should().resideInAPackage("..internal.controller..")

// 4. Mapper 必须在 internal.mapper 里
classes().that().haveSimpleNameEndingWith("Mapper").and().areInterfaces()
    .should().resideInAPackage("..internal.mapper..")

// 5. ServiceImpl 必须在 internal.service.impl 里
classes().that().haveSimpleNameEndingWith("ServiceImpl")
    .should().resideInAPackage("..internal.service.impl..")

// 6. api 包里不许出现 Controller / ServiceImpl
noClasses().that().resideInAPackage("..api..")
    .should().haveSimpleNameEndingWith("Controller")
    .orShould().haveSimpleNameEndingWith("ServiceImpl")

// 7. common 不得反向依赖业务模块
noClasses().that().resideInAPackage("com.hmdp.common..")
    .should().dependOnClassesThat().resideInAnyPackage(
        "com.hmdp.user..", "com.hmdp.shop..", ...)
```

### 实测：规则是真的会拦

我在 `BlogServiceImpl` 里故意加了一个跨模块依赖：

```java
@Resource
private UserMapper violationProbe;   // blog 依赖 user.internal.mapper
```

运行 `mvn test`：

```
Architecture Violation [Priority: MEDIUM] - Rule
'no classes that reside outside of package 'com.hmdp.user..' should depend on
 classes that reside in a package 'com.hmdp.user.internal..'' was violated (1 times):
  ModularityTest.internalPackagesAreNotAccessedFromOtherModules:58

Tests run: 7, Failures: 1
BUILD FAILURE
```

移除违规后，`Tests run: 7, Failures: 0`，构建恢复。

**这就是"生产级"和"练习"的分水岭**：约束是自动执行的，不靠人记住。

---

## 5. 一个容易踩的坑：ArchUnit 只看字节码

我第一次注入违规时**测试没报错**，因为只在 `import` 里加了一行：

```java
import com.hmdp.user.internal.mapper.UserMapper;   // 仅 import，没有使用
```

Java 编译器会**丢弃未使用的 import**，字节码里什么都不剩，ArchUnit 自然看不到。

必须产生**真实的字节码依赖**（字段、方法参数、方法调用）才会被检测到。

这个坑值得记住：**静态分析的边界是字节码，不是源码文本。**

---

## 6. 和真实生产项目的对应

### `macrozheng/mall`（生产级电商）

```
mall/
├── mall-common/     ← 多 Maven 模块
├── mall-admin/      ← 按部署单元切
├── mall-portal/
├── mall-search/
└── ...
```

它用 **Maven 多模块**做物理隔离：`mall-admin` 的 pom 里没有 `mall-portal` 依赖，
就永远引用不到——**编译器帮你拦**。

但注意：`mall-admin` **内部**仍是 `controller/service/dao/dto` 的技术层分包。

### 本分支的做法

单 Maven 模块 + ArchUnit 强制边界。区别在于：

| | mall（多模块） | 本分支（ArchUnit） |
|---|---|---|
| 隔离方式 | Maven 依赖（编译期） | 测试规则（构建期） |
| 违规后果 | 编译失败 | `mvn test` 失败 |
| 构建复杂度 | 高（7 个 pom） | 低（1 个 pom） |
| 模块间能否调用 | 只能走公开包 | 只能走 api 包 |
| 改模块边界成本 | 高（动 pom） | 低（动测试规则） |

**两者都能实现"边界不可越"，只是把约束放在不同层次。** 单模块 + ArchUnit 对中小项目更轻量。

### Spring Modulith（官方方案）

```java
@Test
void verifiesModularStructure() {
    ApplicationModules.of(Application.class).verify();
}
```

理念完全一致，只是它把规则内置化了（`internal` 是约定名，自动识别）。
本分支用 ArchUnit 手工表达了同样的约束。

---

## 7. 这个架构的代价

诚实地说：

| 代价 | 具体表现 |
|---|---|
| **包深度增加** | `com.hmdp.user.internal.service.impl.UserServiceImpl`，路径很长 |
| **移动文件成本高** | 一个类从 internal 提升为 api，要改包名 + 所有引用 |
| **需要维护测试规则** | 新增模块要同步更新 `MODULES` 数组 |
| **单模块内仍可被绕过** | 如果有人删掉测试，约束就没了（多模块不会） |
| **ArchUnit 有学习成本** | 团队要理解 `resideInAPackage`、`dependOnClassesThat` 这些 DSL |
| **过度拆分的诱惑** | 容易把所有东西都想拆成 api，反而增加维护负担 |

**最大的风险**：如果 `api` 包变得很大（什么都被提升为公开），那这个架构就退化成"两个大包"，
边界形同虚设。**api 应该尽可能小**——只暴露真正需要跨模块使用的东西。

本分支里，`user` 模块有 12 个类，只有 6 个进了 api，比例是合适的。

---

## 8. 什么时候该用

**适合：**

- 单体应用但模块边界需要严格守护
- 团队多人协作，怕互相踩踏
- 未来可能拆微服务，现在先理顺边界
- 想在不引入多模块构建复杂度的前提下获得边界保障

**不适合：**

- 代码量很小（< 20 个类），拆 api/internal 是负担
- 模块间交互极其频繁（那说明模块划分本身就错了）
- 团队不愿意维护测试规则（那约束会慢慢失效）

**关键判断**：如果你说不出"这个模块对外提供什么"，那说明还没想清楚模块边界，
这时候先别急着拆 api/internal，先把业务边界理清楚。

---

## 9. 如何验证

```bash
git checkout refactor/modular-monolith

# 1. 编译
mvn clean test-compile -DskipTests

# 2. 边界校验（7 条规则）
mvn test -Dtest=ModularityTest
# 期望：Tests run: 7, Failures: 0

# 3. 亲手验证规则有效（重要！）
#    在任意 internal 类里加一个跨模块字段依赖，例如：
#    @Resource private com.hmdp.user.internal.mapper.UserMapper probe;
#    然后重新 mvn test-compile && mvn test -Dtest=ModularityTest
#    期望：BUILD FAILURE，并指出违规位置
#    验证完记得改回去

# 4. 查看结构
find src/main/java/com/hmdp -maxdepth 2 -type d | sort
```

> 构建注意：项目锁定 Spring Boot 2.3.12 + Java 8，请用 **JDK 8** 编译。
> 若本地 Maven 配置了失效的代理，可用 `mvn -s <干净的settings.xml>` 绕过。
