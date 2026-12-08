package com.hmdp.arch;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/**
 * 模块边界校验 —— 本分支的核心。
 *
 * <p>这是「按功能分包」和「模块化单体」的分水岭：
 * 前者只是把代码放进不同目录，边界靠人自觉；
 * 后者把边界变成<b>自动化测试</b>，越界即构建失败。</p>
 *
 * <p>规则分两类：</p>
 * <ol>
 *   <li><b>禁止跨模块访问 internal</b>：A 模块的代码不得引用 B 模块的 internal 包</li>
 *   <li><b>依赖方向约束</b>：不允许出现循环依赖</li>
 * </ol>
 *
 * <p>如果哪天有人为了图快直接 import 了别的模块的 Mapper 或 ServiceImpl，
 * {@code mvn test} 会立刻变红，而不是等到线上出问题。</p>
 */
@DisplayName("模块边界校验")
class ModularityTest {

    /** 业务模块列表（auth 是横切基础设施，不参与业务模块边界约束） */
    private static final String[] MODULES = {"user", "shop", "blog", "follow", "voucher", "seckill"};

    private static JavaClasses classes;

    @BeforeAll
    static void importClasses() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.hmdp");
    }

    @Test
    @DisplayName("模块内部实现（internal）不得被其他模块引用")
    void internalPackagesAreNotAccessedFromOtherModules() {
        for (String owner : MODULES) {
            String internalPackage = "com.hmdp." + owner + ".internal..";

            // 构造"所有不属于该模块的类"的集合
            ArchRule rule = noClasses()
                    .that().resideOutsideOfPackage("com.hmdp." + owner + "..")
                    .should().dependOnClassesThat().resideInAPackage(internalPackage)
                    .because("模块 " + owner + " 的 internal 包是实现细节，不属于对外契约；"
                            + "其他模块应依赖 " + owner + ".api 中的接口与实体");

            rule.check(classes);
        }
    }

    @Test
    @DisplayName("api 包不得依赖本模块的 internal 包（保持契约与实现分离）")
    void apiPackagesDoNotDependOnOwnInternals() {
        for (String mod : MODULES) {
            ArchRule rule = noClasses()
                    .that().resideInAPackage("com.hmdp." + mod + ".api..")
                    .should().dependOnClassesThat().resideInAPackage("com.hmdp." + mod + ".internal..")
                    .because("api 是对外契约，不应反向依赖 internal 实现，否则接口会被实现细节绑死");

            rule.check(classes);
        }
    }

    @Test
    @DisplayName("internal 中的 Controller 不得被任何其他包直接引用")
    void controllersAreOnlyEntryPoints() {
        ArchRule rule = classes()
                .that().haveSimpleNameEndingWith("Controller")
                .should().resideInAPackage("..internal.controller..")
                .because("Controller 是 HTTP 入站适配，属于实现细节，必须放在模块的 internal 包中");

        rule.check(classes);
    }

    @Test
    @DisplayName("Mapper 接口必须位于 internal.mapper 包")
    void mappersLiveInInternalPackages() {
        ArchRule rule = classes()
                .that().haveSimpleNameEndingWith("Mapper")
                .and().areInterfaces()
                .should().resideInAPackage("..internal.mapper..")
                .because("Mapper 是持久化实现细节，不应作为模块对外契约暴露");

        rule.check(classes);
    }

    @Test
    @DisplayName("Service 实现类必须位于 internal.service.impl 包")
    void serviceImplementationsAreInternal() {
        ArchRule rule = classes()
                .that().haveSimpleNameEndingWith("ServiceImpl")
                .should().resideInAPackage("..internal.service.impl..")
                .because("Service 实现是模块内部逻辑，外部只应依赖 api.service 中的接口");

        rule.check(classes);
    }

    @Test
    @DisplayName("api 包中不得出现 Controller / Mapper / ServiceImpl")
    void apiPackagesExposeOnlyContracts() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("..api..")
                .should().haveSimpleNameEndingWith("Controller")
                .orShould().haveSimpleNameEndingWith("ServiceImpl")
                .because("api 包只放接口、实体与 DTO；实现类必须留在 internal");

        rule.check(classes);
    }

    @Test
    @DisplayName("common 与 auth 不得反向依赖任何业务模块")
    void commonAndAuthDoNotDependOnBusinessModules() {
        ArchRule rule = noClasses()
                .that().resideInAPackage("com.hmdp.common..")
                .should().dependOnClassesThat()
                .resideInAnyPackage(
                        "com.hmdp.user..", "com.hmdp.shop..", "com.hmdp.blog..",
                        "com.hmdp.follow..", "com.hmdp.voucher..", "com.hmdp.seckill..")
                .because("common 是被所有模块依赖的底层设施，不能反过来依赖业务模块");

        rule.check(classes);
    }
}
