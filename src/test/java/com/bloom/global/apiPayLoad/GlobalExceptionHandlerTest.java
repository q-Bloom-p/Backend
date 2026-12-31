package com.bloom.global.apiPayLoad;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bloom.global.apiPayLoad.handler.GlobalExceptionHandler;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@ExtendWith(OutputCaptureExtension.class)
class GlobalExceptionHandlerTest {

    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new TestController())
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    @Test
    @DisplayName("DB 제약조건 위반은 409를 반환한다")
    void dataIntegrityViolation() throws Exception {
        mockMvc.perform(get("/conflict"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("COMMON_409_01"));
    }

    @Test
    @DisplayName("컨트롤러 안의 인증 실패는 401을 반환한다")
    void authenticationFailure() throws Exception {
        mockMvc.perform(get("/login-failure"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("COMMON_401_01"));
    }

    @Test
    @DisplayName("지원하지 않는 메서드는 Allow 헤더와 함께 405를 반환한다")
    void methodNotAllowed() throws Exception {
        mockMvc.perform(delete("/conflict"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(header().string("Allow", "GET"))
                .andExpect(jsonPath("$.code").value("COMMON_405_01"));
    }

    @Test
    @DisplayName("지원하지 않는 Content-Type은 415를 반환한다")
    void unsupportedMediaType() throws Exception {
        mockMvc.perform(post("/body").contentType(MediaType.APPLICATION_XML).content("<age>1</age>"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(header().exists("Accept"))
                .andExpect(jsonPath("$.code").value("COMMON_415_01"));
    }

    @Test
    @DisplayName("잘못된 JSON은 400을 반환하고 본문 값을 로그에 남기지 않는다")
    void unreadableBody(CapturedOutput output) throws Exception {
        mockMvc.perform(post("/body").contentType(MediaType.APPLICATION_JSON).content("{\"age\": \"secret-value\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON_400_03"));

        assertThat(output).contains("요청 본문 파싱 실패").doesNotContain("secret-value");
    }

    private record TestRequest(int age) {
    }

    @RestController
    private static class TestController {

        @GetMapping("/conflict")
        void conflict() {
            throw new DataIntegrityViolationException("duplicate key");
        }

        @GetMapping("/login-failure")
        void loginFailure() {
            throw new BadCredentialsException("bad credentials");
        }

        @PostMapping("/body")
        void body(@RequestBody TestRequest request) {
        }
    }
}
