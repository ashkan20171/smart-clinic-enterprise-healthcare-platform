package com.ashkan.smartclinic;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:smartclinic-test;DB_CLOSE_DELAY=-1",
    "APP_ADMIN_USERNAME=test-admin",
    "APP_ADMIN_PASSWORD=test-admin-password-123",
    "security.jwt.secret=test-secret-key-for-jwt-signing-at-least-32-bytes"
})
@AutoConfigureMockMvc
class SmartClinicBackendApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @Test void loginReturnsBearerToken() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"test-admin\",\"password\":\"test-admin-password-123\"}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.accessToken").isNotEmpty())
            .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }

    @Test void protectedEndpointRejectsAnonymousRequest() throws Exception {
        mvc.perform(get("/api/patients")).andExpect(status().isUnauthorized());
    }

    @Test void issuedTokenCanAccessProtectedEndpoint() throws Exception {
        String response = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"test-admin\",\"password\":\"test-admin-password-123\"}"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        JsonNode json = mapper.readTree(response);
        mvc.perform(get("/api/patients").header("Authorization", "Bearer " + json.get("accessToken").asText()))
            .andExpect(status().isOk());
    }

    @Test void adminMutationIsRecordedInAuditLog() throws Exception {
        String response = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"test-admin\",\"password\":\"test-admin-password-123\"}"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String token = mapper.readTree(response).get("accessToken").asText();
        mvc.perform(post("/api/patients").header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"fullName\":\"Audit Patient\",\"email\":\"audit@example.test\",\"phone\":\"123456789\"}"))
            .andExpect(status().isCreated());
        mvc.perform(get("/api/audit-logs").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].username").value("test-admin"))
            .andExpect(jsonPath("$.content[0].action").value("CREATE"));
    }

    @Test void receptionistCannotReadMedicalRecords() throws Exception {
        String adminLogin = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"test-admin\",\"password\":\"test-admin-password-123\"}"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String adminToken = mapper.readTree(adminLogin).get("accessToken").asText();
        mvc.perform(post("/api/users").header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"frontdesk\",\"password\":\"reception-password-123\",\"role\":\"RECEPTIONIST\"}"))
            .andExpect(status().isCreated());
        String receptionistLogin = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"frontdesk\",\"password\":\"reception-password-123\"}"))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String receptionistToken = mapper.readTree(receptionistLogin).get("accessToken").asText();
        mvc.perform(get("/api/medical-records").header("Authorization", "Bearer " + receptionistToken))
            .andExpect(status().isForbidden());
    }
}
