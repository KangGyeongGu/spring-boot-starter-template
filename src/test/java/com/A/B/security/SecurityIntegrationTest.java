package com.A.B.security;

import com.A.B.common.config.JwtProperties;
import com.A.B.common.security.JwtTokenProvider;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;


@SpringBootTest
@AutoConfigureMockMvc
@Tag("integration")
@ActiveProfiles("local")
@Import(SecurityIntegrationTest.TestProtectedController.class)
class SecurityIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private JwtProperties jwtProperties;

    @RestController
    static class TestProtectedController {

        @GetMapping("/api/v1/ping")
        public String ping() {
            return "pong";
        }

        @GetMapping("/api/v1/admin")
        @PreAuthorize("hasRole('ADMIN')")
        public String admin() {
            return "admin";
        }
    }

    @Test
    void protectedEndpoint_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/v1/ping"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"))
                .andExpect(header().exists("X-Request-ID"))
                .andExpect(jsonPath("$.meta.requestId").isNotEmpty());
    }

    @Test
    void protectedEndpoint_withExpiredToken_returnsTokenExpired() throws Exception {
        JwtTokenProvider expiredProvider = new JwtTokenProvider(
                new JwtProperties(jwtProperties.secretKey(), Duration.ofSeconds(-60), Duration.ofDays(14)));

        String expiredToken = expiredProvider.createAccessToken("1", List.of("ROLE_USER"));

        mockMvc.perform(get("/api/v1/ping").header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("TOKEN_EXPIRED"));
    }

    @Test
    void protectedEndpoint_withUserToken_returns200() throws Exception {
        String token = jwtTokenProvider.createAccessToken("1", List.of("ROLE_USER"));

        mockMvc.perform(get("/api/v1/ping").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void adminEndpoint_withUserToken_returns403() throws Exception {
        String token = jwtTokenProvider.createAccessToken("1", List.of("ROLE_USER"));

        mockMvc.perform(get("/api/v1/admin").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("ACCESS_DENIED"));
    }

    @Test
    void adminEndpoint_withAdminToken_returns200() throws Exception {
        String token = jwtTokenProvider.createAccessToken("1", List.of("ROLE_ADMIN"));

        mockMvc.perform(get("/api/v1/admin").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }
}
