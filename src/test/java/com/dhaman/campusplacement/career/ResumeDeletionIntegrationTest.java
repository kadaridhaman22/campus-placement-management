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
import static org.hamcrest.Matchers.nullValue;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ResumeDeletionIntegrationTest {
    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void studentCanDeleteResumeWithoutDeletingCareerProfile() throws Exception {
        String email = "resume-delete-" + UUID.randomUUID() + "@example.com";
        String candidateBody = mockMvc.perform(post("/api/v1/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Resume Delete Test","email":"%s","phone":"9000000000","graduationYear":2027}
                                """.formatted(email)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long candidateId = objectMapper.readTree(candidateBody).get("id").asLong();

        mockMvc.perform(put("/api/v1/career/profiles/{candidateId}", candidateId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"skills":"Java, SQL","careerInterests":"Backend","cgpa":8.0,
                                 "projectCount":2,"experienceMonths":0,"certificationCount":1}
                                """))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/api/v1/career/profiles/{candidateId}/resume", candidateId))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/career/profiles/{candidateId}", candidateId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.candidateId").value(candidateId))
                .andExpect(jsonPath("$.skills").value("Java, SQL"))
                .andExpect(jsonPath("$.resumeFileName").value(nullValue()));

        // Deletion is idempotent: repeating it does not remove the student's profile.
        mockMvc.perform(delete("/api/v1/career/profiles/{candidateId}/resume", candidateId))
                .andExpect(status().isNoContent());
    }
}