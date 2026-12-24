package com.eqwl.pv.common;

/**
 * 租户/场站上下文（ThreadLocal），由 {@link AuthInterceptor} 在请求进入时写入、请求结束时清理。
 * <p>依据：方案 5.2 common/TenantContext.java“租户/场站上下文（ThreadLocal）”；
 * PRD 10.1 数据隔离“逻辑隔离为主：租户ID + 行级权限……API网关按租户注入过滤条件”。</p>
 */
public final class TenantContext {

    private static final ThreadLocal<AuthUser> HOLDER = new ThreadLocal<>();

    private TenantContext() {
    }

    public static void set(AuthUser user) {
        HOLDER.set(user);
    }

    public static AuthUser get() {
        return HOLDER.get();
    }

    public static Long getTenantId() {
        AuthUser user = HOLDER.get();
        return user == null ? null : user.tenantId();
    }

    public static Long getStationId() {
        AuthUser user = HOLDER.get();
        return user == null ? null : user.stationId();
    }

    public static void clear() {
        HOLDER.remove();
    }
}