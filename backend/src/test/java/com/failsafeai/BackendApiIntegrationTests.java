package com.failsafeai;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import com.failsafeai.repository.ApplicationRepository;
import com.failsafeai.repository.RiskAssessmentRepository;
import com.failsafeai.repository.RecommendationRepository;
import com.failsafeai.repository.SimulationRepository;
import com.failsafeai.repository.TaskRepository;
import com.failsafeai.entity.UserEntity;
import com.failsafeai.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
class BackendApiIntegrationTests {

    private static final String PASSWORD = "Strong-Test-Password-123!";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository users;

    @Autowired
    private ApplicationRepository applications;

    @Autowired
    private TaskRepository tasks;

    @Autowired
    private RiskAssessmentRepository riskAssessments;

    @Autowired
    private RecommendationRepository recommendationRepository;

    @Autowired
    private SimulationRepository simulations;

    @Test
    void studentCanManageApplicationWorkflowWithAuthorizationAndValidation() throws Exception {
        String email = "student-" + UUID.randomUUID() + "@example.com";
        String otherEmail = "other-" + UUID.randomUUID() + "@example.com";

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("fullName", "Test Student", "email", email, "password", PASSWORD))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("email", email, "password", PASSWORD))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.email").value(email))
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();
        String token = accessToken(loginResult);

        mockMvc.perform(get("/api/applications"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Authentication is required"));
        mockMvc.perform(get("/api/applications").header("Authorization", "Bearer invalid.token.value"))
                .andExpect(status().isUnauthorized());

        long applicationId = createApplication(token);
        mockMvc.perform(patch("/api/applications/" + applicationId + "/status")
                .with(bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("status", "SUBMITTED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUBMITTED"));

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("fullName", "Other Student", "email", otherEmail, "password", PASSWORD))))
                .andExpect(status().isCreated());
        String otherToken = login(otherEmail);
        mockMvc.perform(get("/api/applications/" + applicationId).with(bearer(otherToken)))
                .andExpect(status().isForbidden());

        long prerequisiteId = createTask(token, applicationId, "Submit transcript");
        long dependentId = createTask(token, applicationId, "Complete institute review");

        mockMvc.perform(post("/api/applications/" + applicationId + "/dependencies")
                .with(bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("prerequisiteTaskId", prerequisiteId, "dependentTaskId", dependentId))))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/api/tasks/" + dependentId + "/status")
                .with(bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("status", "COMPLETED"))))
                .andExpect(status().isConflict());

        mockMvc.perform(post("/api/applications/" + applicationId + "/dependencies")
                .with(bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("prerequisiteTaskId", dependentId, "dependentTaskId", prerequisiteId))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("This dependency would create a circular workflow"));

        mockMvc.perform(post("/api/applications/" + applicationId + "/documents")
                .with(bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of(
                        "documentType", "TRANSCRIPT",
                        "fileName", "transcript.pdf",
                        "contentType", "application/pdf",
                        "storageReference", "private://student/transcript.pdf",
                        "required", true))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.verificationStatus").value("PENDING"))
                .andExpect(jsonPath("$.storageReference").doesNotExist());

        mockMvc.perform(post("/api/applications")
                .with(bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("type", "SCHOLARSHIP", "title", " ",
                        "deadline", LocalDate.now(ZoneOffset.UTC).plusDays(5).toString()))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details.title").exists());
    }

    @Test
    void syntheticScholarshipScenarioProducesRiskChainRecommendationsAndSimulation() throws Exception {
        String demoEmail = "demo.student@failsafe.local";
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("email", demoEmail, "password", "FailSafe-Demo-2026!"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();
        String token = accessToken(loginResult);

        UserEntity demo = users.findByEmailIgnoreCase(demoEmail).orElseThrow();
        var demoApplication = applications.findAllByOwnerIdOrderByDeadlineAsc(demo.getId()).stream()
                .filter(application -> application.getTitle().startsWith("Synthetic:"))
                .findFirst().orElseThrow();
        long applicationId = demoApplication.getId();

        mockMvc.perform(get("/api/applications/" + applicationId + "/risk").with(bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.classification").value("CRITICAL"))
                .andExpect(jsonPath("$.score").isNumber())
                .andExpect(jsonPath("$.deadlineRisk").value(75));

        mockMvc.perform(get("/api/applications/" + applicationId + "/failure-chain").with(bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.edges").isArray())
                .andExpect(jsonPath("$.criticalPathTitles").isArray());

        mockMvc.perform(get("/api/applications/" + applicationId + "/recommendations").with(bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").isNotEmpty());

        Map<Long, Integer> durations = tasks.findAllByApplicationIdOrderByDueDateAsc(applicationId).stream()
                .collect(java.util.stream.Collectors.toMap(task -> task.getId(), task -> 2));
        mockMvc.perform(post("/api/applications/" + applicationId + "/simulate")
                .with(bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("taskDurationDays", durations, "verificationDelayDays", 3))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.baselineScore").isNumber())
                .andExpect(jsonPath("$.projectedScore").isNumber())
                .andExpect(jsonPath("$.projectedCompletion").isNotEmpty());

        org.junit.jupiter.api.Assertions.assertTrue(riskAssessments.findTopByApplication_IdOrderByCreatedAtDesc(applicationId).isPresent());
        org.junit.jupiter.api.Assertions.assertFalse(recommendationRepository.findAllByApplication_IdAndResolvedFalseOrderByCreatedAtDesc(applicationId).isEmpty());
        org.junit.jupiter.api.Assertions.assertFalse(simulations.findAllByApplication_IdOrderByCreatedAtDesc(applicationId).isEmpty());
    }

    private long createApplication(String token) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/applications")
                .with(bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("type", "SCHOLARSHIP", "title", "Merit award",
                        "deadline", LocalDate.now(ZoneOffset.UTC).plusDays(20).toString()))))
                .andExpect(status().isCreated())
                .andReturn();
        return readId(result);
    }

    private long createTask(String token, long applicationId, String title) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/applications/" + applicationId + "/tasks")
                .with(bearer(token))
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("title", title, "description", "Test workflow task"))))
                .andExpect(status().isCreated())
                .andReturn();
        return readId(result);
    }

    private String login(String email) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json(Map.of("email", email, "password", PASSWORD))))
                .andExpect(status().isOk())
                .andReturn();
        return accessToken(result);
    }

    private String accessToken(MvcResult result) throws Exception {
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("accessToken").asText();
    }

    private RequestPostProcessor bearer(String token) {
        return request -> {
            request.addHeader("Authorization", "Bearer " + token);
            return request;
        };
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    private long readId(MvcResult result) throws Exception {
        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        return response.get("id").asLong();
    }
}
