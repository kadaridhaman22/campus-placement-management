package com.dhaman.campusplacement.security;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
@SpringBootTest(properties={"app.security.mode=firebase","app.security.firebase.project-id=test-project"})
@AutoConfigureMockMvc
class FirebaseSecurityConfigurationTest {
 @Autowired private MockMvc mockMvc;
 @Test void protectedAdminEndpointsRejectAnonymousRequests()throws Exception{mockMvc.perform(get("/api/v1/admin/student-registry")).andExpect(status().isUnauthorized());}
 @Test void healthAndPublicJobListingsRemainPublic()throws Exception{mockMvc.perform(get("/api/v1/health")).andExpect(status().isOk());mockMvc.perform(get("/api/v1/jobs")).andExpect(status().isOk());}
}
