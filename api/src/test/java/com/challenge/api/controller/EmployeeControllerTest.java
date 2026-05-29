package com.challenge.api.controller;

import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getAllEmployeesReturnsEmployees() throws Exception {
        mockMvc.perform(get("/api/v1/employee"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getEmployeeByUuidReturnsEmployee() throws Exception {
        String uuid = createEmployeeAndReturnUuid();

        mockMvc.perform(get("/api/v1/employee/{uuid}", uuid))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(uuid))
                .andExpect(jsonPath("$.fullName").value("Katherine Johnson"));
    }

    @Test
    void getEmployeeByUuidReturnsNotFoundWhenMissing() throws Exception {
        mockMvc.perform(get("/api/v1/employee/{uuid}", "11111111-1111-1111-1111-111111111111"))
                .andExpect(status().isNotFound());
    }

    @Test
    void createEmployeeReturnsCreatedEmployee() throws Exception {
        String requestBody =
                """
                {
                  "firstName": "Katherine",
                  "lastName": "Johnson",
                  "salary": 135000,
                  "age": 34,
                  "jobTitle": "Mathematician",
                  "email": "katherine.johnson@example.com"
                }
                """;

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.uuid", notNullValue()))
                .andExpect(jsonPath("$.fullName").value("Katherine Johnson"))
                .andExpect(jsonPath("$.email").value("katherine.johnson@example.com"));
    }

    @Test
    void createEmployeeReturnsBadRequestForInvalidEmployee() throws Exception {
        String requestBody =
                """
                {
                  "firstName": "",
                  "lastName": "Johnson",
                  "salary": 135000,
                  "age": 34,
                  "jobTitle": "Mathematician",
                  "email": "katherine.johnson@example.com"
                }
                """;

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    private String createEmployeeAndReturnUuid() throws Exception {
        String requestBody =
                """
                {
                  "firstName": "Katherine",
                  "lastName": "Johnson",
                  "salary": 135000,
                  "age": 34,
                  "jobTitle": "Mathematician",
                  "email": "katherine.johnson@example.com"
                }
                """;

        MvcResult result = mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andReturn();

        return JsonPath.read(result.getResponse().getContentAsString(), "$.uuid");
    }
}
