package com.bloom.domain.example;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bloom.domain.example.entity.Example;
import com.bloom.domain.example.repository.ExampleRepository;
import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ExampleApiTest {

    private static final String PATH = "/api/v1/example";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ExampleRepository exampleRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    @DisplayName("예제를 생성하면 DB에 저장된다")
    void create() throws Exception {
        String body = mockMvc.perform(post(PATH).with(user("tester"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"bloom\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isSuccess").value(true))
                .andExpect(jsonPath("$.code").value("COMMON_201"))
                .andExpect(jsonPath("$.data.name").value("bloom"))
                .andReturn().getResponse().getContentAsString();

        Number id = JsonPath.read(body, "$.data.id");
        entityManager.flush();
        entityManager.clear();
        assertThat(exampleRepository.findById(id.longValue()))
                .get().extracting(Example::getName).isEqualTo("bloom");
    }

    @Test
    @DisplayName("이름이 비어 있으면 400을 반환한다")
    void createWithBlankName() throws Exception {
        mockMvc.perform(post(PATH).with(user("tester"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": \"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("COMMON_400_01"));
    }

    @Test
    @DisplayName("예제를 조회한다")
    void getExample() throws Exception {
        Example example = exampleRepository.save(Example.builder().name("bloom").build());

        mockMvc.perform(get(PATH + "/{id}", example.getId()).with(user("tester")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(example.getId()));
    }

    @Test
    @DisplayName("없는 예제를 조회하면 404를 반환한다")
    void getUnknownExample() throws Exception {
        mockMvc.perform(get(PATH + "/{id}", 0).with(user("tester")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("EXAMPLE_404_01"));
    }
}
