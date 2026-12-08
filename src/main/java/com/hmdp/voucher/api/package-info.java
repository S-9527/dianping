/**
 * 优惠券模块 —— 公开 API。
 *
 * <p>本包及其子包是 voucher 模块对外暴露的契约，<b>其他模块可以依赖</b>。</p>
 *
 * <p>公开类型：</p>
 * <ul>
 *   <li>{@link com.hmdp.voucher.api.entity.Voucher}</li>
 *   <li>{@link com.hmdp.voucher.api.entity.SeckillVoucher}</li>
 *   <li>{@link com.hmdp.voucher.api.service.IVoucherService}</li>
 * </ul>
 *
 * <p>模块职责：普通券、秒杀券的创建与查询</p>
 *
 * <p><b>注意：</b>voucher.internal 下的任何类型都不属于公开契约，
 * 其他模块不得引用。此约束由 {@code ModularityTest} 强制校验，违反将导致构建失败。</p>
 */
package com.hmdp.voucher.api;
