package com.dhaman.campusplacement;

import com.fasterxml.jackson.databind.JsonNode;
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
class PlacementWorkflowIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;

    @Test
    void candidateCanApplyForJobAndApplicationCanProgress() throws Exception {
        String email = "student-" + UUID.randomUUID() + "@example.com";

        String candidateJson = """
                {
                  "fullName": "Test Student",
                  "email": "%s",
                  "phone": "9000000000",
                  "graduationYear": 2026
                }
                """.formatted(email);

        String candidateResponse = mockMvc.perform(post("/api/v1/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(candidateJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fullName").value("Test Student"))
                .andReturn().getResponse().getContentAsString();

        long candidateId = objectMapper.readTree(candidateResponse).get("id").asLong();

        String jobJson = """
                {
                  "title": "Junior Java Developer",
                  "company": "Example Technologies",
                  "location": "Hyderabad",
                  "description": "Entry-level Java backend role.",
                  "salaryRange": "3-5 LPA"
                }
                """;

        String jobResponse = mockMvc.perform(post("/api/v1/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jobJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.active").value(true))
                .andReturn().getResponse().getContentAsString();

        long jobId = objectMapper.readTree(jobResponse).get("id").asLong();

        String applyJson = """
                {"candidateId": %d, "jobId": %d}
                """.formatted(candidateId, jobId);

        String applicationResponse = mockMvc.perform(post("/api/v1/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(applyJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("APPLIED"))
                .andReturn().getResponse().getContentAsString();

        long applicationId = objectMapper.readTree(applicationResponse).get("id").asLong();

        mockMvc.perform(post("/api/v1/applications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(applyJson))
                .andExpect(status().isConflict());

        mockMvc.perform(patch("/api/v1/applications/{id}/status", applicationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"UNDER_REVIEW\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UNDER_REVIEW"));

        mockMvc.perform(patch("/api/v1/applications/{id}/status", applicationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"SHORTLISTED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SHORTLISTED"));

        mockMvc.perform(patch("/api/v1/applications/{id}/status", applicationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"HIRED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("HIRED"));

        mockMvc.perform(patch("/api/v1/applications/{id}/status", applicationId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"REJECTED\"}"))
                .andExpect(status().isConflict());

        mockMvc.perform(get("/api/v1/applications/candidate/{id}", candidateId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/api/v1/applications/job/{id}", jobId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void duplicateCandidateEmailReturnsConflict() throws Exception {
        String email = "duplicate-" + UUID.randomUUID() + "@example.com";
        String request = """
                {"fullName":"Duplicate Candidate","email":"%s","phone":"9000000000","graduationYear":2026}
                """.formatted(email);

        mockMvc.perform(post("/api/v1/candidates")
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/candidates")
                        .contentType(MediaType.APPLICATION_JSON).content(request))
                .andExpect(status().isConflict());
    }

    @Test
    void closedJobDoesNotAcceptApplications() throws Exception {
        String email = "closed-job-" + UUID.randomUUID() + "@example.com";
        String candidateJson = """
                {"fullName":"Test Candidate","email":"%s","phone":"9000000000","graduationYear":2026}
                """.formatted(email);
        String candidateResponse = mockMvc.perform(post("/api/v1/candidates")
                        .contentType(MediaType.APPLICATION_JSON).content(candidateJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long candidateId = objectMapper.readTree(candidateResponse).get("id").asLong();

        String jobJson = """
                {"title":"Closed Role","company":"Example Co","location":"Warangal","description":"A role that is now closed."}
                """;
        String jobResponse = mockMvc.perform(post("/api/v1/jobs")
                        .contentType(MediaType.APPLICATION_JSON).content(jobJson))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long jobId = objectMapper.readTree(jobResponse).get("id").asLong();

        mockMvc.perform(patch("/api/v1/jobs/{id}/close", jobId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));

        String applyJson = """
                {"candidateId": %d, "jobId": %d}
                """.formatted(candidateId, jobId);
        mockMvc.perform(post("/api/v1/applications")
                        .contentType(MediaType.APPLICATION_JSON).content(applyJson))
                .andExpect(status().isConflict());
    }

    @Test
    void invalidJobRequestReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "",
                                  "company": "",
                                  "location": "",
                                  "description": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").exists());
    }

    @Test
    void unknownJobReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/jobs/999999"))
                .andExpect(status().isNotFound());
    }
}
