/*
 * File: EmployeePayrollDTOTest.java
 * Description: JUnit 5 unit tests for EmployeePayrollDTO constructors,
 *              getters, setters, null/empty name handling, and boundary salaries.
 *
 * Name: Ashish Srivastava
 * Date: 16/11/2026
 */

package com.bridgelabz.employeepayrollapp.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmployeePayrollDTOTest {

    // Test parameterized constructor and getters.
    @Test
    void testParameterizedConstructor() {
        EmployeePayrollDTO dto = new EmployeePayrollDTO("Lisa", 2000.0);

        assertEquals("Lisa", dto.getName());
        assertEquals(2000.0, dto.getSalary());
    }

    // Test default constructor initializes fields to Java defaults.
    @Test
    void testDefaultConstructorInitialValues() {
        EmployeePayrollDTO dto = new EmployeePayrollDTO();

        assertNull(dto.getName());
        assertEquals(0.0, dto.getSalary());
    }

    // Test default constructor and setters.
    @Test
    void testDefaultConstructorAndSetters() {
        EmployeePayrollDTO dto = new EmployeePayrollDTO();

        dto.setName("John");
        dto.setSalary(3000.0);

        assertEquals("John", dto.getName());
        assertEquals(3000.0, dto.getSalary());
    }

    // Test overwriting existing DTO fields via setters.
    @Test
    void testOverwriteFieldsViaSetters() {
        EmployeePayrollDTO dto = new EmployeePayrollDTO("Lisa", 2000.0);

        dto.setName("Rahul Verma");
        dto.setSalary(75000.50);

        assertEquals("Rahul Verma", dto.getName());
        assertEquals(75000.50, dto.getSalary());
    }

    // Test zero salary boundary value via constructor and setter.
    @Test
    void testZeroSalaryBoundary() {
        EmployeePayrollDTO dto = new EmployeePayrollDTO("Intern", 0.0);
        assertEquals("Intern", dto.getName());
        assertEquals(0.0, dto.getSalary());

        dto.setSalary(5000.0);
        dto.setSalary(0.0);
        assertEquals(0.0, dto.getSalary());
    }

    // Test fractional decimal salary precision.
    @Test
    void testFractionalDecimalSalary() {
        EmployeePayrollDTO dto = new EmployeePayrollDTO("Priya", 45678.75);
        assertEquals(45678.75, dto.getSalary(), 1e-9);

        dto.setSalary(1234.567);
        assertEquals(1234.567, dto.getSalary(), 1e-9);
    }

    // Test large salary boundary values.
    @Test
    void testLargeSalaryBoundary() {
        EmployeePayrollDTO dto = new EmployeePayrollDTO("Executive", 1_000_000_000.99);
        assertEquals(1_000_000_000.99, dto.getSalary(), 1e-6);

        dto.setSalary(Double.MAX_VALUE);
        assertEquals(Double.MAX_VALUE, dto.getSalary());
    }

    // Test null, empty, and whitespace-only name values.
    @Test
    void testNullAndEmptyNameValues() {
        EmployeePayrollDTO nullNameDto = new EmployeePayrollDTO(null, 1500.0);
        assertNull(nullNameDto.getName());
        assertEquals(1500.0, nullNameDto.getSalary());

        nullNameDto.setName("");
        assertEquals("", nullNameDto.getName());

        nullNameDto.setName("   ");
        assertEquals("   ", nullNameDto.getName());
    }
}
