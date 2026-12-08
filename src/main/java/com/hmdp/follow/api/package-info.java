/**
 * 关注模块 —— 公开 API。
 *
 * <p>本包及其子包是 follow 模块对外暴露的契约，<b>其他模块可以依赖</b>。</p>
 *
 * <p>公开类型：</p>
 * <ul>
 *   <li>{@link com.hmdp.follow.api.entity.Follow}</li>
 *   <li>{@link com.hmdp.follow.api.service.IFollowService}</li>
 * </ul>
 *
 * <p>模块职责：关注/取关、共同关注</p>
 *
 * <p><b>注意：</b>follow.internal 下的任何类型都不属于公开契约，
 * 其他模块不得引用。此约束由 {@code ModularityTest} 强制校验，违反将导致构建失败。</p>
 */
package com.hmdp.follow.api;
