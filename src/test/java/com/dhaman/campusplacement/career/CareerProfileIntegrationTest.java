package com.dhaman.campusplacement.career;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CareerProfileIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void studentCanCreateCareerProfileAndGetReadinessScore() throws Exception {
        String candidateJson = """
                {"fullName":"CareerFlow Test","email":"career-%s@example.com","phone":"9000000000","graduationYear":2026}
                """.formatted(UUID.randomUUID());

        String candidateBody = mockMvc.perform(post("/api/v1/candidates")
                        .contentType(MediaType.APPLICATION_JSON).content(candidateJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long candidateId = objectMapper.readTree(candidateBody).get("id").asLong();

        String profileJson = """
                {
                  "skills":"Java, Spring Boot, SQL",
                  "careerInterests":"Backend development",
                  "cgpa":8.2,
                  "projectCount":2,
                  "experienceMonths":3,
                  "certificationCount":1
                }
                """;

        mockMvc.perform(put("/api/v1/career/profiles/{candidateId}", candidateId)
                        .contentType(MediaType.APPLICATION_JSON).content(profileJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.candidateId").value(candidateId))
                .andExpect(jsonPath("$.cgpa").value(8.2));

        mockMvc.perform(get("/api/v1/career/profiles/{candidateId}/score", candidateId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maximumScore").value(100))
                .andExpect(jsonPath("$.totalScore").isNumber())
                .andExpect(jsonPath("$.breakdown.skills").value(7.5));
    }

    @Test
    void profileRejectsCgpaOutsideTenPointScale() throws Exception {
        String candidateJson = """
                {"fullName":"Invalid CGPA Test","email":"cgpa-%s@example.com","phone":"9000000000","graduationYear":2026}
                """.formatted(UUID.randomUUID());

        String candidateBody = mockMvc.perform(post("/api/v1/candidates")
                        .contentType(MediaType.APPLICATION_JSON).content(candidateJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long candidateId = objectMapper.readTree(candidateBody).get("id").asLong();

        String invalidProfile = """
                {"skills":"Java","careerInterests":"Backend","cgpa":12.0,
                 "projectCount":1,"experienceMonths":0,"certificationCount":0}
                """;

        mockMvc.perform(put("/api/v1/career/profiles/{candidateId}", candidateId)
                        .contentType(MediaType.APPLICATION_JSON).content(invalidProfile))
                .andExpect(status().isBadRequest());
    }
}
