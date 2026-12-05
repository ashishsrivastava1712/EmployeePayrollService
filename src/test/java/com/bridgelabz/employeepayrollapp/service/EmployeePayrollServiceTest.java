/*
 * File: EmployeePayrollServiceTest.java
 * Description: JUnit 5 unit tests for in-memory Employee Payroll List
 *              operations, boundary lookups, updates, and deletions in the Service Layer.
 *
 * Name: Ashish Srivastava
 * Date: 16/11/2026
 */

package com.bridgelabz.employeepayrollapp.service;

import com.bridgelabz.employeepayrollapp.dto.EmployeePayrollDTO;
import com.bridgelabz.employeepayrollapp.model.EmployeePayrollModel;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EmployeePayrollServiceTest {

    private EmployeePayrollService employeePayrollService;

    // Create a fresh Service object before every test.
    @BeforeEach
    void setUp() {
        employeePayrollService = new EmployeePayrollService();
    }

    // Test retrieving all employees from an empty List.
    @Test
    void testGetEmployeePayrollDataInitiallyEmpty() {
        List<EmployeePayrollModel> employees =
                employeePayrollService.getEmployeePayrollData();

        assertNotNull(employees);
        assertTrue(employees.isEmpty());
    }

    // Test adding a single employee to the List.
    @Test
    void testAddEmployeePayrollData() {
        EmployeePayrollDTO dto = new EmployeePayrollDTO("Lisa", 2000.0);

        EmployeePayrollModel employee =
                employeePayrollService.addEmployeePayrollData(dto);

        assertNotNull(employee);
        assertEquals("Lisa", employee.getName());
        assertEquals(2000.0, employee.getSalary());
        assertEquals(1, employeePayrollService.getEmployeePayrollData().size());
    }

    // Test adding multiple employees preserves insertion order and exact field values.
    @Test
    void testAddMultipleEmployeesPreservesInsertionOrder() {
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Alice", 0.0));
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Bob", 54321.75));
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Charlie", 1_500_000.50));

        List<EmployeePayrollModel> employees =
                employeePayrollService.getEmployeePayrollData();

        assertEquals(3, employees.size());
        assertEquals("Alice", employees.get(0).getName());
        assertEquals(0.0, employees.get(0).getSalary());
        assertEquals("Bob", employees.get(1).getName());
        assertEquals(54321.75, employees.get(1).getSalary());
        assertEquals("Charlie", employees.get(2).getName());
        assertEquals(1_500_000.50, employees.get(2).getSalary());
    }

    // Test retrieving employees by 1-based position across multiple records.
    @Test
    void testGetEmployeePayrollDataById() {
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Lisa", 2000.0));
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("John", 3500.50));
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Maya", 6000.0));

        EmployeePayrollModel first = employeePayrollService.getEmployeePayrollDataById(1);
        EmployeePayrollModel second = employeePayrollService.getEmployeePayrollDataById(2);
        EmployeePayrollModel third = employeePayrollService.getEmployeePayrollDataById(3);

        assertNotNull(first);
        assertEquals("Lisa", first.getName());
        assertEquals(2000.0, first.getSalary());

        assertNotNull(second);
        assertEquals("John", second.getName());
        assertEquals(3500.50, second.getSalary());

        assertNotNull(third);
        assertEquals("Maya", third.getName());
        assertEquals(6000.0, third.getSalary());
    }

    // Test returning null when looking up an ID on an empty List.
    @Test
    void testGetEmployeePayrollDataByInvalidIdWhenEmpty() {
        assertNull(employeePayrollService.getEmployeePayrollDataById(1));
    }

    // Test returning null for zero and negative 1-based IDs.
    @Test
    void testGetEmployeePayrollDataByZeroAndNegativeIds() {
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Lisa", 2000.0));

        assertNull(employeePayrollService.getEmployeePayrollDataById(0));
        assertNull(employeePayrollService.getEmployeePayrollDataById(-1));
        assertNull(employeePayrollService.getEmployeePayrollDataById(-100));
    }

    // Test returning null for IDs greater than the current List size.
    @Test
    void testGetEmployeePayrollDataByIdExceedingListSize() {
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Lisa", 2000.0));
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("John", 3000.0));

        assertNull(employeePayrollService.getEmployeePayrollDataById(3));
        assertNull(employeePayrollService.getEmployeePayrollDataById(99));
    }

    // Test updating the single employee in the List.
    @Test
    void testUpdateEmployeePayrollData() {
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Lisa", 2000.0));

        EmployeePayrollModel updatedEmployee =
                employeePayrollService.updateEmployeePayrollData(
                        new EmployeePayrollDTO("Lisa Updated", 2500.75)
                );

        assertNotNull(updatedEmployee);
        assertEquals("Lisa Updated", updatedEmployee.getName());
        assertEquals(2500.75, updatedEmployee.getSalary());
        assertEquals(1, employeePayrollService.getEmployeePayrollData().size());
        assertEquals("Lisa Updated", employeePayrollService.getEmployeePayrollDataById(1).getName());
    }

    // Test updating when multiple employees exist only modifies the first employee.
    @Test
    void testUpdateEmployeePayrollDataWhenMultipleExistOnlyUpdatesFirst() {
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("First", 1000.0));
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Second", 2000.0));
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Third", 3000.0));

        EmployeePayrollModel updated = employeePayrollService.updateEmployeePayrollData(
                new EmployeePayrollDTO("First Replaced", 9999.99)
        );

        assertNotNull(updated);
        assertEquals("First Replaced", updated.getName());
        assertEquals(9999.99, updated.getSalary());

        List<EmployeePayrollModel> all = employeePayrollService.getEmployeePayrollData();
        assertEquals(3, all.size());
        assertEquals("First Replaced", all.get(0).getName());
        assertEquals(9999.99, all.get(0).getSalary());
        assertEquals("Second", all.get(1).getName());
        assertEquals(2000.0, all.get(1).getSalary());
        assertEquals("Third", all.get(2).getName());
        assertEquals(3000.0, all.get(2).getSalary());
    }

    // Test updating when the List is empty returns null.
    @Test
    void testUpdateEmployeePayrollDataWhenListIsEmpty() {
        EmployeePayrollModel employee =
                employeePayrollService.updateEmployeePayrollData(
                        new EmployeePayrollDTO("Lisa", 2500.0)
                );

        assertNull(employee);
        assertTrue(employeePayrollService.getEmployeePayrollData().isEmpty());
    }

    // Test deleting the only employee from the List.
    @Test
    void testDeleteEmployeePayrollDataSingleRecord() {
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Lisa", 2000.0));

        Map<String, Object> response =
                employeePayrollService.deleteEmployeePayrollData(1);

        assertEquals("Employee deleted successfully", response.get("message"));
        assertEquals(1, response.get("id"));
        assertTrue(employeePayrollService.getEmployeePayrollData().isEmpty());
    }

    // Test deleting the first employee shifts remaining records and updates size.
    @Test
    void testDeleteFirstEmployeeShiftsRemainingRecords() {
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Alice", 1000.0));
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Bob", 2000.0));
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Charlie", 3000.0));

        Map<String, Object> response = employeePayrollService.deleteEmployeePayrollData(1);

        assertEquals("Employee deleted successfully", response.get("message"));
        assertEquals(1, response.get("id"));

        List<EmployeePayrollModel> remaining = employeePayrollService.getEmployeePayrollData();
        assertEquals(2, remaining.size());
        assertEquals("Bob", remaining.get(0).getName());
        assertEquals("Charlie", remaining.get(1).getName());
        assertEquals("Bob", employeePayrollService.getEmployeePayrollDataById(1).getName());
        assertEquals("Charlie", employeePayrollService.getEmployeePayrollDataById(2).getName());
    }

    // Test deleting a middle employee preserves order of surrounding records.
    @Test
    void testDeleteMiddleEmployeePreservesOrder() {
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Alice", 1000.0));
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Bob", 2000.0));
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Charlie", 3000.0));

        Map<String, Object> response = employeePayrollService.deleteEmployeePayrollData(2);

        assertEquals("Employee deleted successfully", response.get("message"));
        assertEquals(2, response.get("id"));

        List<EmployeePayrollModel> remaining = employeePayrollService.getEmployeePayrollData();
        assertEquals(2, remaining.size());
        assertEquals("Alice", remaining.get(0).getName());
        assertEquals("Charlie", remaining.get(1).getName());
    }

    // Test deleting the last employee preserves all preceding records.
    @Test
    void testDeleteLastEmployeePreservesPrecedingRecords() {
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Alice", 1000.0));
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Bob", 2000.0));
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Charlie", 3000.0));

        Map<String, Object> response = employeePayrollService.deleteEmployeePayrollData(3);

        assertEquals("Employee deleted successfully", response.get("message"));
        assertEquals(3, response.get("id"));

        List<EmployeePayrollModel> remaining = employeePayrollService.getEmployeePayrollData();
        assertEquals(2, remaining.size());
        assertEquals("Alice", remaining.get(0).getName());
        assertEquals("Bob", remaining.get(1).getName());
        assertNull(employeePayrollService.getEmployeePayrollDataById(3));
    }

    // Test deleting an employee with an invalid ID on an empty List.
    @Test
    void testDeleteEmployeePayrollDataWithInvalidIdWhenEmpty() {
        Map<String, Object> response =
                employeePayrollService.deleteEmployeePayrollData(1);

        assertEquals("Employee not found", response.get("message"));
        assertEquals(1, response.get("id"));
        assertTrue(employeePayrollService.getEmployeePayrollData().isEmpty());
    }

    // Test deleting with zero, negative, and out-of-range IDs leaves existing data intact.
    @Test
    void testDeleteEmployeePayrollDataWithZeroNegativeAndOutOfRangeIds() {
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Alice", 1000.0));
        employeePayrollService.addEmployeePayrollData(new EmployeePayrollDTO("Bob", 2000.0));

        Map<String, Object> zeroResponse = employeePayrollService.deleteEmployeePayrollData(0);
        assertEquals("Employee not found", zeroResponse.get("message"));
        assertEquals(0, zeroResponse.get("id"));

        Map<String, Object> negativeResponse = employeePayrollService.deleteEmployeePayrollData(-5);
        assertEquals("Employee not found", negativeResponse.get("message"));
        assertEquals(-5, negativeResponse.get("id"));

        Map<String, Object> outOfRangeResponse = employeePayrollService.deleteEmployeePayrollData(3);
        assertEquals("Employee not found", outOfRangeResponse.get("message"));
        assertEquals(3, outOfRangeResponse.get("id"));

        assertEquals(2, employeePayrollService.getEmployeePayrollData().size());
        assertEquals("Alice", employeePayrollService.getEmployeePayrollDataById(1).getName());
        assertEquals("Bob", employeePayrollService.getEmployeePayrollDataById(2).getName());
    }
}
