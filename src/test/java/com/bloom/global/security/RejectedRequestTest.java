package com.bloom.global.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.ActiveProfiles;

/** 에러 디스패치까지 확인해야 하므로 MockMvc가 아닌 실제 서버로 검증합니다. */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class RejectedRequestTest {

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private JwtProvider jwtProvider;

    @Test
    @DisplayName("방화벽이 거부한 URL은 401이 아닌 공통 형식의 400을 반환한다")
    void rejectedUrl() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(
                        URI.create("http://localhost:%d/api/v1/example//1".formatted(port)))
                .header("Authorization", "Bearer " + jwtProvider.createAccessToken(1L, "USER"))
                .build();

        HttpResponse<String> response = HttpClient.newHttpClient()
                .send(request, HttpResponse.BodyHandlers.ofString());

        assertThat(response.statusCode()).isEqualTo(400);
        assertThat(response.body()).contains("COMMON_400_01");
    }
}
