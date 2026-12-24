package com.eqwl.pv.common;

import com.eqwl.pv.domain.entity.PvStation;
import com.eqwl.pv.mapper.PvStationMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * 最小鉴权 + 数据范围校验拦截器（路线 A 以拦截器替代网关鉴权，方案 2.2 / 5.2）。
 * <ol>
 *   <li>校验 Authorization: Bearer &lt;JWT&gt;，解析 tenantId / stationId / role 写入 {@link TenantContext}；</li>
 *   <li>请求携带 stationId 参数时校验数据范围：不得超出令牌绑定场站，且场站必须归属当前租户
 *       （PRD 10.1 租户ID + 行级权限；方案 3.2 租户/场站数据范围过滤）；</li>
 *   <li>采集触发接口 /api/pv/collect/trigger 仅 ADMIN 角色可调（方案 5.4 接口表）。</li>
 * </ol>
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AuthInterceptor.class);
    public static final String COLLECT_TRIGGER_PATH = "/api/pv/collect/trigger";

    private final JwtUtil jwtUtil;
    private final PvStationMapper pvStationMapper;
    private final ObjectMapper objectMapper;

    public AuthInterceptor(JwtUtil jwtUtil, PvStationMapper pvStationMapper, ObjectMapper objectMapper) {
        this.jwtUtil = jwtUtil;
        this.pvStationMapper = pvStationMapper;
        this.objectMapper = objectMapper;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String header = request.getHeader("Authorization");
        if (!StringUtils.hasText(header) || !header.startsWith("Bearer ")) {
            return reject(response, R.CODE_UNAUTHORIZED, "未登录或令牌缺失");
        }
        String token = header.substring("Bearer ".length()).trim();
        AuthUser user;
        try {
            user = jwtUtil.parseToken(token);
        } catch (JwtException | IllegalArgumentException e) {
            log.warn("JWT 校验失败: {}", e.getMessage());
            return reject(response, R.CODE_UNAUTHORIZED, "令牌无效或已过期");
        }
        if (user.tenantId() == null) {
            return reject(response, R.CODE_UNAUTHORIZED, "令牌缺少租户信息");
        }
        TenantContext.set(user);

        // 场站数据范围校验
        String stationIdParam = request.getParameter("stationId");
        if (StringUtils.hasText(stationIdParam)) {
            long stationId;
            try {
                stationId = Long.parseLong(stationIdParam);
            } catch (NumberFormatException e) {
                return reject(response, R.CODE_BAD_REQUEST, "stationId 参数格式错误");
            }
            if (user.stationId() != null && !user.stationId().equals(stationId)) {
                return reject(response, R.CODE_FORBIDDEN, "无权访问该场站数据");
            }
            PvStation station = pvStationMapper.selectById(stationId);
            if (station == null || !user.tenantId().equals(station.getTenantId())) {
                return reject(response, R.CODE_FORBIDDEN, "无权访问该场站数据");
            }
        }

        // 运维采集触发接口仅 ADMIN 可调（方案 5.4）
        if (COLLECT_TRIGGER_PATH.equals(request.getRequestURI())
                && !AuthUser.ROLE_ADMIN.equals(user.role())) {
            return reject(response, R.CODE_FORBIDDEN, "仅 ADMIN 角色可调用");
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        TenantContext.clear();
    }

    private boolean reject(HttpServletResponse response, int code, String msg) throws IOException {
        response.setStatus(code);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(R.fail(code, msg)));
        return false;
    }
}