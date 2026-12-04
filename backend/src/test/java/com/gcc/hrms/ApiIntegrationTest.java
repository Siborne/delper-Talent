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
