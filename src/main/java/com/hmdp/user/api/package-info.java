/**
 * 用户模块 —— 公开 API。
 *
 * <p>本包及其子包是 user 模块对外暴露的契约，<b>其他模块可以依赖</b>。</p>
 *
 * <p>公开类型：</p>
 * <ul>
 *   <li>{@link com.hmdp.user.api.entity.User}</li>
 *   <li>{@link com.hmdp.user.api.dto.UserDTO}</li>
 *   <li>{@link com.hmdp.user.api.service.IUserService}</li>
 * </ul>
 *
 * <p>模块职责：用户注册登录、签到、用户信息查询</p>
 *
 * <p><b>注意：</b>user.internal 下的任何类型都不属于公开契约，
 * 其他模块不得引用。此约束由 {@code ModularityTest} 强制校验，违反将导致构建失败。</p>
 */
package com.hmdp.user.api;
