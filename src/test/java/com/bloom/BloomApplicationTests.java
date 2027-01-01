package com.bloom;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bloom.global.security.JwtProvider;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BloomApplicationTests {

    private static final String UNKNOWN_PATH = "/api/v1/unknown";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtProvider jwtProvider;

    @Test
    @DisplayName("DB 연결을 포함한 헬스 체크가 성공한다")
    void healthCheck() throws Exception {
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    @DisplayName("Swagger 문서는 인증 없이 조회할 수 있다")
    void apiDocs() throws Exception {
        mockMvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("토큰이 없으면 공통 응답 형식으로 401을 반환한다")
    void unauthorized() throws Exception {
        mockMvc.perform(get(UNKNOWN_PATH))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", "Bearer"))
                .andExpect(jsonPath("$.isSuccess").value(false))
                .andExpect(jsonPath("$.code").value("COMMON_401_01"));
    }

    @Test
    @DisplayName("access 토큰으로 인증하면 필터를 통과한다")
    void accessToken() throws Exception {
        mockMvc.perform(get(UNKNOWN_PATH).header("Authorization", "Bearer " + jwtProvider.createAccessToken(1L, "USER")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("COMMON_404_01"));
    }

    @Test
    @DisplayName("Bearer 스킴은 대소문자를 구분하지 않는다")
    void lowerCaseBearer() throws Exception {
        mockMvc.perform(get(UNKNOWN_PATH).header("Authorization", "bearer " + jwtProvider.createAccessToken(1L, "USER")))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("refresh 토큰은 인증에 사용할 수 없다")
    void refreshToken() throws Exception {
        mockMvc.perform(get(UNKNOWN_PATH).header("Authorization", "Bearer " + jwtProvider.createRefreshToken(1L)))
                .andExpect(status().isUnauthorized());
    }
}
