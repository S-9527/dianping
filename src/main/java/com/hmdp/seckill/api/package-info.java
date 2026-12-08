/**
 * 秒杀模块 —— 公开 API。
 *
 * <p>本包及其子包是 seckill 模块对外暴露的契约，<b>其他模块可以依赖</b>。</p>
 *
 * <p>公开类型：</p>
 * <ul>
 *   <li>{@link com.hmdp.seckill.api.entity.VoucherOrder}</li>
 *   <li>{@link com.hmdp.seckill.api.service.IVoucherOrderService}</li>
 * </ul>
 *
 * <p>模块职责：秒杀下单、库存扣减、异步订单落库</p>
 *
 * <p><b>注意：</b>seckill.internal 下的任何类型都不属于公开契约，
 * 其他模块不得引用。此约束由 {@code ModularityTest} 强制校验，违反将导致构建失败。</p>
 */
package com.hmdp.seckill.api;
