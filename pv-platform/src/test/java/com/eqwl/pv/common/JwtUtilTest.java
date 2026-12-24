package com.eqwl.pv.common;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtUtilTest {

    private static final String SECRET = "unit-test-secret-key-for-pv-platform-1234567890";

    @Test
    void generateAndParse() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 12);
        String token = jwtUtil.generateToken("zhang", 1001L, 2L, "ADMIN");
        AuthUser user = jwtUtil.parseToken(token);
        assertEquals("zhang", user.username());
        assertEquals(1001L, user.tenantId());
        assertEquals(2L, user.stationId());
        assertEquals("ADMIN", user.role());
    }

    @Test
    void parseWithoutStationScope() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 12);
        String token = jwtUtil.generateToken("li", 1001L, null, "VIEWER");
        AuthUser user = jwtUtil.parseToken(token);
        assertNull(user.stationId());
        assertEquals("VIEWER", user.role());
    }

    @Test
    void rejectTamperedToken() {
        JwtUtil jwtUtil = new JwtUtil(SECRET, 12);
        String token = jwtUtil.generateToken("zhang", 1001L, null, "ADMIN");
        String tampered = token.substring(0, token.length() - 2) + "xx";
        assertThrows(JwtException.class, () -> jwtUtil.parseToken(tampered));
    }

    @Test
    void rejectExpiredToken() {
        // expireHours=0 -> 过期时间即为签发时间
        JwtUtil jwtUtil = new JwtUtil(SECRET, 0);
        String token = jwtUtil.generateToken("zhang", 1001L, null, "ADMIN");
        assertThrows(ExpiredJwtException.class, () -> jwtUtil.parseToken(token));
    }
}