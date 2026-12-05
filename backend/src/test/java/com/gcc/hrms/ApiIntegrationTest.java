package com.gcc.hrms;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers(disabledWithoutDocker = true)
class ApiIntegrationTest {

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.4")
            .withDatabaseName("hrms")
            .withUsername("hrms")
            .withPassword("hrms")
            .withInitScript("db/init.sql");

    @Container
    static GenericContainer<?> redis = new GenericContainer<>("redis:7.4-alpine")
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
        registry.add("app.jwt.secret", () -> "integration-test-secret-key-at-least-32-bytes");
    }

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Test
    void loginReturnsRoleAndEmployeeId() throws Exception {
        JsonNode body = login("employee", "Talent123!");

        assertThat(body.path("success").asBoolean()).isTrue();
        assertThat(body.path("data").path("role").asText()).isEqualTo("EMPLOYEE");
        assertThat(body.path("data").path("employeeId").asLong()).isEqualTo(3L);
    }

    @Test
    void employeeCannotReadAllEmployees() throws Exception {
        String token = token("employee", "Talent123!");

        JsonNode body = getJson("/api/employees?page=1&size=10", token);

        assertThat(body.path("data").path("total").asLong()).isEqualTo(1L);
        assertThat(body.path("data").path("items").get(0).path("empNo").asText()).isEqualTo("EMP0003");
    }

    @Test
    void managerOnlySeesOwnDepartment() throws Exception {
        String token = token("manager", "Talent123!");

        JsonNode body = getJson("/api/employees?page=1&size=10", token);

        assertThat(body.path("data").path("total").asLong()).isEqualTo(2L);
        assertThat(body.path("data").path("items").findValuesAsText("departmentName"))
                .containsOnly("研发部");
    }

    @Test
    void employeeCannotGenerateSalaries() throws Exception {
        String token = token("employee", "Talent123!");

        mockMvc.perform(post("/api/salaries")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"month\":\"2026-12\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void employeeCannotReadCompanySalarySummary() throws Exception {
        String token = token("employee", "Talent123!");

        mockMvc.perform(get("/api/salaries/summary?month=2026-12")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void managerCannotReadSalarySummaryWithoutHrApproval() throws Exception {
        String token = token("manager", "Talent123!");

        mockMvc.perform(get("/api/salaries/summary?month=2026-12")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void raiseGoesFromManagerToHrThenUpdatesBaseSalary() throws Exception {
        String employeeToken = token("employee", "Talent123!");
        JsonNode submitted = postJson("/api/raises", employeeToken,
                "{\"targetSalary\":15000,\"reason\":\"本季度独立交付两个模块\"}", 200);
        long raiseId = submitted.path("data").path("id").asLong();
        assertThat(submitted.path("data").path("status").asText()).isEqualTo("PENDING_MANAGER");

        String managerToken = token("manager", "Talent123!");
        JsonNode managerReviewed = postJson("/api/raises/" + raiseId + "/review", managerToken,
                "{\"decision\":\"APPROVE\",\"comment\":\"表现稳定\"}", 200);
        assertThat(managerReviewed.path("data").path("status").asText()).isEqualTo("PENDING_HR");

        String hrToken = token("hr", "Talent123!");
        JsonNode approved = postJson("/api/raises/" + raiseId + "/review", hrToken,
                "{\"decision\":\"APPROVE\"}", 200);
        assertThat(approved.path("data").path("status").asText()).isEqualTo("APPROVED");

        JsonNode employee = getJson("/api/employees/3", employeeToken);
        assertThat(employee.path("data").path("baseSalary").asDouble()).isEqualTo(15000.0);
    }

    @Test
    void hrCanAdjustOneMonthSalary() throws Exception {
        String hrToken = token("hr", "Talent123!");
        postJson("/api/salaries", hrToken, "{\"month\":\"2026-12\"}", 200);
        JsonNode records = getJson("/api/salaries?month=2026-12", hrToken);
        long recordId = records.path("data").get(0).path("id").asLong();
        double before = records.path("data").get(0).path("netSalary").asDouble();

        String payload = "{\"adjustment\":-300,\"reason\":\"迟到扣款\"}";
        String response = mockMvc.perform(put("/api/salaries/" + recordId + "/adjustment")
                        .header("Authorization", "Bearer " + hrToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        JsonNode body = objectMapper.readTree(response);

        assertThat(body.path("data").path("adjustment").asDouble()).isEqualTo(-300.0);
        assertThat(body.path("data").path("netSalary").asDouble()).isEqualTo(before - 300);
    }

    @Test
    void employeeCanRevokePendingRaise() throws Exception {
        String token = token("employee", "Talent123!");
        clearPendingRaise(token);
        JsonNode submitted = postJson("/api/raises", token,
                "{\"targetSalary\":20000,\"reason\":\"希望调整薪资\"}", 200);
        long raiseId = submitted.path("data").path("id").asLong();

        String response = mockMvc.perform(post("/api/raises/" + raiseId + "/revoke")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        JsonNode body = objectMapper.readTree(response);

        assertThat(body.path("data").path("status").asText()).isEqualTo("REVOKED");
    }

    @Test
    void hrCanSendBackManagerApprovedRaise() throws Exception {
        String employeeToken = token("employee", "Talent123!");
        clearPendingRaise(employeeToken);
        JsonNode submitted = postJson("/api/raises", employeeToken,
                "{\"targetSalary\":30000,\"reason\":\"承担了额外职责\"}", 200);
        long raiseId = submitted.path("data").path("id").asLong();

        String managerToken = token("manager", "Talent123!");
        postJson("/api/raises/" + raiseId + "/review", managerToken,
                "{\"decision\":\"APPROVE\"}", 200);

        String hrToken = token("hr", "Talent123!");
        String response = mockMvc.perform(post("/api/raises/" + raiseId + "/send-back")
                        .header("Authorization", "Bearer " + hrToken))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        JsonNode body = objectMapper.readTree(response);

        assertThat(body.path("data").path("status").asText()).isEqualTo("PENDING_MANAGER");
        assertThat(body.path("data").path("managerName").asText()).isEmpty();

        mockMvc.perform(post("/api/raises/" + raiseId + "/revoke")
                        .header("Authorization", "Bearer " + employeeToken))
                .andExpect(status().isOk());
    }

    @Test
    void adminProfileIsBoundToEmployee() throws Exception {
        String token = token("admin", "Admin123!");

        JsonNode body = getJson("/api/profile", token);

        assertThat(body.path("data").path("employee").path("name").asText()).isEqualTo("方舟");
    }

    @Test
    void salaryExportReturnsXlsx() throws Exception {
        String token = token("admin", "Admin123!");
        postJson("/api/salaries", token, "{\"month\":\"2026-12\"}", 200);

        byte[] body = mockMvc.perform(get("/api/exports/salaries?month=2026-12")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        assertThat(body).startsWith((byte) 0x50, (byte) 0x4B);
    }

    @Test
    void performanceDepartmentFilterIsApplied() throws Exception {
        String token = token("admin", "Admin123!");

        JsonNode body = getJson("/api/performances?month=2026-12&departmentId=3", token);

        assertThat(body.path("data").size()).isEqualTo(1);
        assertThat(body.path("data").get(0).path("employeeName").asText()).isEqualTo("许安");
    }

    @Test
    void invalidMonthReturnsUnifiedError() throws Exception {
        String token = token("admin", "Admin123!");

        JsonNode body = postJson("/api/salaries", token, "{\"month\":\"2026-13\"}", 400);

        assertThat(body.path("success").asBoolean()).isFalse();
        assertThat(body.path("message").asText()).contains("月份");
    }

    @Test
    void exportReturnsCsvWithBom() throws Exception {
        String token = token("admin", "Admin123!");

        byte[] body = mockMvc.perform(get("/api/employees/export")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        assertThat(body).startsWith((byte) 0xEF, (byte) 0xBB, (byte) 0xBF);
        assertThat(new String(body, java.nio.charset.StandardCharsets.UTF_8)).contains("陈默");
    }

    private String token(String username, String password) throws Exception {
        return login(username, password).path("data").path("token").asText();
    }

    private void clearPendingRaise(String token) throws Exception {
        JsonNode raises = getJson("/api/raises", token);
        for (JsonNode raise : raises.path("data")) {
            String status = raise.path("status").asText();
            if ("PENDING_MANAGER".equals(status)) {
                mockMvc.perform(post("/api/raises/" + raise.path("id").asLong() + "/revoke")
                        .header("Authorization", "Bearer " + token));
            }
        }
    }

    private JsonNode login(String username, String password) throws Exception {
        String payload = objectMapper.writeValueAsString(
                java.util.Map.of("username", username, "password", password));
        String response = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        return objectMapper.readTree(response);
    }

    private JsonNode getJson(String path, String token) throws Exception {
        String response = mockMvc.perform(get(path).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        return objectMapper.readTree(response);
    }

    private JsonNode postJson(String path, String token, String body, int expectedStatus) throws Exception {
        String response = mockMvc.perform(post(path)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().is(expectedStatus))
                .andReturn()
                .getResponse()
                .getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        return objectMapper.readTree(response);
    }
}
