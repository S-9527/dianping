/**
 * 优惠券模块 —— 内部实现。
 *
 * <p><b>本包及其子包禁止被其他模块引用。</b></p>
 *
 * <p>这里放的是实现细节：Controller（HTTP 入站适配）、Mapper（持久化）、
 * ServiceImpl（业务实现）。它们可以随实现自由变更，不构成任何对外契约。</p>
 *
 * <p>其他模块若需要 voucher 的能力，应当依赖
 * {@link com.hmdp.voucher.api} 中声明的接口与实体。</p>
 *
 * <p>此约束由 {@code ModularityTest} 强制校验：任何跨模块引用 internal 的代码
 * 都会使构建失败。</p>
 */
package com.hmdp.voucher.internal;
