package com.eqwl.pv.common;

/**
 * 当前请求的登录用户信息（由 {@link AuthInterceptor} 解析 JWT 后写入请求上下文）。
 * <p>依据：方案 3.2 权限“最小鉴权：登录 + 租户/场站数据范围过滤”；
 * 方案 6.2 “JWT + 租户/场站范围”。</p>
 *
 * @param username  登录账号（JWT sub）
 * @param tenantId  租户 ID（数据隔离顶层维度，PRD 3.4）
 * @param stationId 令牌绑定的场站 ID；null 表示该租户下限全部场站
 * @param role      角色编码；文档明确约束的角色为 ADMIN（5.4 采集触发接口“仅 ADMIN 角色可调”）
 */
public record AuthUser(String username, Long tenantId, Long stationId, String role) {

    public static final String ROLE_ADMIN = "ADMIN";
}