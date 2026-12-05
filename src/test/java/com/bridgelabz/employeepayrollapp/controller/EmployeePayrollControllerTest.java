/*
 * File: EmployeePayrollControllerTest.java
 * Description: JUnit 5 and standalone MockMvc tests for Employee Payroll REST Controller
 *              covering all CRUD endpoints, boundary paths, multiple records, and JSON payloads.
 *
 * Name: Ashish Srivastava
 * Date: 16/11/2026
 */

package com.bridgelabz.employeepayrollapp.controller;

import com.bridgelabz.employeepayrollapp.service.EmployeePayrollService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class EmployeePayrollControllerTest {

    private MockMvc mockMvc;

    // Create Controller and Service before every test.
    @BeforeEach
    void setUp() {
        EmployeePayrollService service = new EmployeePayrollService();
        EmployeePayrollController controller = new EmployeePayrollController(service);

        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    // Test GET all employees when the List is empty.
    @Test
    void testGetAllEmployeesWhenEmpty() throws Exception {
        mockMvc.perform(get("/employeepayrollservice/"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().json("[]"));
    }

    // Test GET all employees returns multiple records in insertion order.
    @Test
    void testGetAllEmployeesWithMultipleRecords() throws Exception {
        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alice\",\"salary\":50000.0}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Bob\",\"salary\":62500.75}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Charlie\",\"salary\":75000.0}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/employeepayrollservice/"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].name").value("Alice"))
                .andExpect(jsonPath("$[0].salary").value(50000.0))
                .andExpect(jsonPath("$[1].name").value("Bob"))
                .andExpect(jsonPath("$[1].salary").value(62500.75))
                .andExpect(jsonPath("$[2].name").value("Charlie"))
                .andExpect(jsonPath("$[2].salary").value(75000.0));
    }

    // Test GET employee by valid 1-based IDs across multiple records.
    @Test
    void testGetEmployeeByIdSuccess() throws Exception {
        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Lisa\",\"salary\":2000.0}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Rahul\",\"salary\":55000.5}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/employeepayrollservice/get/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("Lisa"))
                .andExpect(jsonPath("$.salary").value(2000.0));

        mockMvc.perform(get("/employeepayrollservice/get/2"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("Rahul"))
                .andExpect(jsonPath("$.salary").value(55000.5));
    }

    // Test GET employee by ID when the List is empty returns 404.
    @Test
    void testGetEmployeeByIdNotFoundWhenEmpty() throws Exception {
        mockMvc.perform(get("/employeepayrollservice/get/1"))
                .andExpect(status().isNotFound());
    }

    // Test GET employee by boundary IDs (0, negative, > size) returns 404.
    @Test
    void testGetEmployeeByIdBoundaryNotFound() throws Exception {
        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Lisa\",\"salary\":2000.0}"))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/employeepayrollservice/get/0"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/employeepayrollservice/get/-1"))
                .andExpect(status().isNotFound());

        mockMvc.perform(get("/employeepayrollservice/get/2"))
                .andExpect(status().isNotFound());
    }

    // Test POST request to create an employee.
    @Test
    void testCreateEmployeeSuccess() throws Exception {
        String employeeJson = """
                {
                    "name": "Lisa",
                    "salary": 2000
                }
                """;

        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeJson))
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("Lisa"))
                .andExpect(jsonPath("$.salary").value(2000.0));
    }

    // Test POST request with boundary zero and fractional salaries.
    @Test
    void testCreateEmployeeWithBoundarySalaries() throws Exception {
        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Intern\",\"salary\":0.0}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Intern"))
                .andExpect(jsonPath("$.salary").value(0.0));

        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Senior Engineer\",\"salary\":125432.85}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Senior Engineer"))
                .andExpect(jsonPath("$.salary").value(125432.85));
    }

    // Test PUT request updates the first employee and leaves subsequent records untouched.
    @Test
    void testUpdateEmployeeSuccess() throws Exception {
        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"First\",\"salary\":2000.0}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Second\",\"salary\":4000.0}"))
                .andExpect(status().isCreated());

        String updateJson = """
                {
                    "name": "First Updated",
                    "salary": 3250.5
                }
                """;

        mockMvc.perform(put("/employeepayrollservice/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.name").value("First Updated"))
                .andExpect(jsonPath("$.salary").value(3250.5));

        mockMvc.perform(get("/employeepayrollservice/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("First Updated"))
                .andExpect(jsonPath("$[0].salary").value(3250.5))
                .andExpect(jsonPath("$[1].name").value("Second"))
                .andExpect(jsonPath("$[1].salary").value(4000.0));
    }

    // Test PUT request when the List is empty returns 404.
    @Test
    void testUpdateEmployeeWhenListIsEmptyReturnsNotFound() throws Exception {
        String employeeJson = """
                {
                    "name": "Lisa",
                    "salary": 2500
                }
                """;

        mockMvc.perform(put("/employeepayrollservice/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(employeeJson))
                .andExpect(status().isNotFound());
    }

    // Test DELETE request removes target middle employee and preserves remaining order.
    @Test
    void testDeleteEmployeeSuccess() throws Exception {
        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Alice\",\"salary\":1000.0}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Bob\",\"salary\":2000.0}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Charlie\",\"salary\":3000.0}"))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/employeepayrollservice/delete/2"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Employee deleted successfully"))
                .andExpect(jsonPath("$.id").value(2));

        mockMvc.perform(get("/employeepayrollservice/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("Alice"))
                .andExpect(jsonPath("$[1].name").value("Charlie"));
    }

    // Test DELETE request when the List is empty returns 404 with error JSON.
    @Test
    void testDeleteEmployeeNotFoundWhenEmpty() throws Exception {
        mockMvc.perform(delete("/employeepayrollservice/delete/1"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("Employee not found"))
                .andExpect(jsonPath("$.id").value(1));
    }

    // Test DELETE request with boundary IDs (0, negative, > size) returns 404 and preserves data.
    @Test
    void testDeleteEmployeeBoundaryIdsNotFound() throws Exception {
        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Lisa\",\"salary\":2000.0}"))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/employeepayrollservice/delete/0"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee not found"))
                .andExpect(jsonPath("$.id").value(0));

        mockMvc.perform(delete("/employeepayrollservice/delete/-3"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee not found"))
                .andExpect(jsonPath("$.id").value(-3));

        mockMvc.perform(delete("/employeepayrollservice/delete/2"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee not found"))
                .andExpect(jsonPath("$.id").value(2));

        mockMvc.perform(get("/employeepayrollservice/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Lisa"));
    }

    // Test complete employee CRUD flow using the same in-memory List.
    @Test
    void testCompleteEmployeePayrollFlow() throws Exception {
        String createJson = """
                {
                    "name": "Lisa",
                    "salary": 2000
                }
                """;

        // Create employee.
        mockMvc.perform(post("/employeepayrollservice/create")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Lisa"))
                .andExpect(jsonPath("$.salary").value(2000.0));

        // Verify employee is present in the List.
        mockMvc.perform(get("/employeepayrollservice/"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Lisa"));

        // Retrieve employee by ID.
        mockMvc.perform(get("/employeepayrollservice/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Lisa"))
                .andExpect(jsonPath("$.salary").value(2000.0));

        String updateJson = """
                {
                    "name": "Lisa",
                    "salary": 2500
                }
                """;

        // Update employee.
        mockMvc.perform(put("/employeepayrollservice/update")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Lisa"))
                .andExpect(jsonPath("$.salary").value(2500.0));

        // Verify updated salary.
        mockMvc.perform(get("/employeepayrollservice/get/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.salary").value(2500.0));

        // Delete employee.
        mockMvc.perform(delete("/employeepayrollservice/delete/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Employee deleted successfully"))
                .andExpect(jsonPath("$.id").value(1));

        // Verify employee has been removed.
        mockMvc.perform(get("/employeepayrollservice/"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }
}
