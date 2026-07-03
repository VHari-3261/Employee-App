package com.example.rest.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.rest.model.Employee;
import com.example.rest.services.service;

@SpringBootTest
@AutoConfigureMockMvc
class ViewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private service employeeService;

    @Test
    void saveEmployeeShouldRedirectToSuccessPageWithSavedEmployeeId() throws Exception {
        var result = mockMvc.perform(post("/employee/save")
                        .param("name", "Asha")
                        .param("dept", "IT")
                        .param("salary", "9000"))
                .andExpect(status().is3xxRedirection())
                .andReturn();

        assertThat(result.getResponse().getRedirectedUrl()).startsWith("/employee-success?id=");
    }

    @Test
    void viewEmployeePageShouldLoadEmployeeDetails() throws Exception {
        Employee saved = employeeService.saveEmployee(new Employee(null, "Asha", "IT", 9000.0));

        mockMvc.perform(get("/employee-view").param("id", String.valueOf(saved.getId())))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Employee Details")));
    }

    @Test
    void apiShouldPersistEmployeeToDatabase() throws Exception {
        mockMvc.perform(post("/api/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Ravi\",\"dept\":\"HR\",\"salary\":5500.0}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Ravi"))
                .andExpect(jsonPath("$.dept").value("HR"));
    }
}
