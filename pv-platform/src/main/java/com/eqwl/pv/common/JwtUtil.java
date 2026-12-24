package com.eqwl.pv.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * 最小鉴权 JWT 工具：HS256 签名，载荷包含 sub(账号)、tenantId、stationId(可选)、role。
 * <p>依据：方案 6.2 “auth（最小）……本期可内嵌于 gateway（JWT + 租户/场站范围）”；
 * 路线 A 无网关，由拦截器承担同等鉴权职责（方案 2.2 / 5.2）。</p>
 */
@Component
public class JwtUtil {

    public static final String CLAIM_TENANT_ID = "tenantId";
    public static final String CLAIM_STATION_ID = "stationId";
    public static final String CLAIM_ROLE = "role";

    private final SecretKey key;
    private final long expireMillis;

    public JwtUtil(@Value("${pv.auth.secret}") String secret,
                   @Value("${pv.auth.expire-hours:12}") long expireHours) {
        // HS256 要求密钥不少于 256 bit（32 字节）
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expireMillis = expireHours * 3600_000L;
    }

    public String generateToken(String username, Long tenantId, Long stationId, String role) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .subject(username)
                .claim(CLAIM_TENANT_ID, tenantId)
                .claim(CLAIM_STATION_ID, stationId)
                .claim(CLAIM_ROLE, role)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expireMillis))
                .signWith(key)
                .compact();
    }

    /**
     * 解析并校验令牌，非法或过期抛出 {@link JwtException}。
     */
    public AuthUser parseToken(String token) throws JwtException {
        Claims claims = Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        Number tenantId = claims.get(CLAIM_TENANT_ID, Number.class);
        Number stationId = claims.get(CLAIM_STATION_ID, Number.class);
        String role = claims.get(CLAIM_ROLE, String.class);
        return new AuthUser(
                claims.getSubject(),
                tenantId == null ? null : tenantId.longValue(),
                stationId == null ? null : stationId.longValue(),
                role);
    }
}