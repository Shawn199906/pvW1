package com.eqwl.pv.common;

import com.eqwl.pv.domain.entity.PvStation;
import com.eqwl.pv.mapper.PvStationMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthInterceptorTest {

    private static final String SECRET = "unit-test-secret-key-for-pv-platform-1234567890";

    private JwtUtil jwtUtil;
    private PvStationMapper stationMapper;
    private MockMvc mockMvc;

    @RestController
    static class PingController {
        @GetMapping("/api/pv/ping")
        public R<Map<String, Object>> ping() {
            return R.ok(Map.of("tenantId", TenantContext.getTenantId()));
        }

        @PostMapping("/api/pv/collect/trigger")
        public R<Void> trigger() {
            return R.ok();
        }
    }

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil(SECRET, 12);
        stationMapper = mock(PvStationMapper.class);
        ObjectMapper objectMapper = new ObjectMapper();
        AuthInterceptor interceptor = new AuthInterceptor(jwtUtil, stationMapper, objectMapper);
        mockMvc = MockMvcBuilders.standaloneSetup(new PingController())
                .addInterceptors(interceptor)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private void givenStation(long id, long tenantId) {
        PvStation station = new PvStation();
        station.setId(id);
        station.setTenantId(tenantId);
        when(stationMapper.selectById(id)).thenReturn(station);
    }

    @Test
    void missingTokenReturns401() throws Exception {
        mockMvc.perform(get("/api/pv/ping"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    void invalidTokenReturns401() throws Exception {
        mockMvc.perform(get("/api/pv/ping").header("Authorization", "Bearer bad.token.value"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value(401));
    }

    @Test
    void validTokenPassesAndSetsTenantContext() throws Exception {
        String token = jwtUtil.generateToken("zhang", 1001L, null, "VIEWER");
        mockMvc.perform(get("/api/pv/ping").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0))
                .andExpect(jsonPath("$.data.tenantId").value(1001));
    }

    @Test
    void stationOfOwnTenantPasses() throws Exception {
        givenStation(1L, 1001L);
        String token = jwtUtil.generateToken("zhang", 1001L, null, "VIEWER");
        mockMvc.perform(get("/api/pv/ping").param("stationId", "1").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }

    @Test
    void stationOfOtherTenantRejected403() throws Exception {
        givenStation(2L, 2002L);
        String token = jwtUtil.generateToken("zhang", 1001L, null, "VIEWER");
        mockMvc.perform(get("/api/pv/ping").param("stationId", "2").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    void stationOutsideTokenScopeRejected403() throws Exception {
        String token = jwtUtil.generateToken("zhang", 1001L, 1L, "VIEWER");
        mockMvc.perform(get("/api/pv/ping").param("stationId", "9").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));
    }

    @Test
    void collectTriggerRequiresAdmin() throws Exception {
        String viewer = jwtUtil.generateToken("zhang", 1001L, null, "VIEWER");
        mockMvc.perform(post("/api/pv/collect/trigger").header("Authorization", "Bearer " + viewer))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value(403));

        String admin = jwtUtil.generateToken("admin", 1001L, null, "ADMIN");
        mockMvc.perform(post("/api/pv/collect/trigger").header("Authorization", "Bearer " + admin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(0));
    }
}