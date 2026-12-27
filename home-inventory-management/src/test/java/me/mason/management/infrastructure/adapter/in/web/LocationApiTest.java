package me.mason.management.infrastructure.adapter.in.web;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class LocationApiTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    @DisplayName("이미 있는 위치 이름을 등록하면 409 와 메시지를 응답한다")
    void duplicateLocationName() throws Exception {
        register("다락").andExpect(status().isOk());

        register("다락")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("이미 존재하는 위치 이름입니다. : 다락"));
    }

    private ResultActions register(String name) throws Exception {
        return mockMvc.perform(post("/locations")
                .contentType(MediaType.APPLICATION_JSON)
                .characterEncoding(StandardCharsets.UTF_8.name())
                .content("{\"name\":\"" + name + "\"}"));
    }
}
