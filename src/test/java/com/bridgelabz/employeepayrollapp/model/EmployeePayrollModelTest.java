/*
 * File: EmployeePayrollModelTest.java
 * Description: JUnit 5 unit tests for EmployeePayrollModel constructors,
 *              getters, setters, null/empty name handling, and boundary salaries.
 *
 * Name: Ashish Srivastava
 * Date: 16/11/2026
 */

package com.bridgelabz.employeepayrollapp.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EmployeePayrollModelTest {

    // Test parameterized constructor and getters.
    @Test
    void testParameterizedConstructor() {
        EmployeePayrollModel employee = new EmployeePayrollModel("Lisa", 2000.0);

        assertEquals("Lisa", employee.getName());
        assertEquals(2000.0, employee.getSalary());
    }

    // Test default constructor initializes fields to Java defaults.
    @Test
    void testDefaultConstructorInitialValues() {
        EmployeePayrollModel employee = new EmployeePayrollModel();

        assertNull(employee.getName());
        assertEquals(0.0, employee.getSalary());
    }

    // Test default constructor and setters.
    @Test
    void testDefaultConstructorAndSetters() {
        EmployeePayrollModel employee = new EmployeePayrollModel();

        employee.setName("John");
        employee.setSalary(3000.0);

        assertEquals("John", employee.getName());
        assertEquals(3000.0, employee.getSalary());
    }

    // Test overwriting existing model fields via setters.
    @Test
    void testOverwriteFieldsViaSetters() {
        EmployeePayrollModel employee = new EmployeePayrollModel("Lisa", 2000.0);

        employee.setName("Ashish Srivastava");
        employee.setSalary(85000.25);

        assertEquals("Ashish Srivastava", employee.getName());
        assertEquals(85000.25, employee.getSalary());
    }

    // Test zero salary boundary value via constructor and setter.
    @Test
    void testZeroSalaryBoundary() {
        EmployeePayrollModel employee = new EmployeePayrollModel("Trainee", 0.0);
        assertEquals("Trainee", employee.getName());
        assertEquals(0.0, employee.getSalary());

        employee.setSalary(10000.0);
        employee.setSalary(0.0);
        assertEquals(0.0, employee.getSalary());
    }

    // Test fractional decimal salary precision.
    @Test
    void testFractionalDecimalSalary() {
        EmployeePayrollModel employee = new EmployeePayrollModel("Neha", 52345.89);
        assertEquals(52345.89, employee.getSalary(), 1e-9);

        employee.setSalary(999.125);
        assertEquals(999.125, employee.getSalary(), 1e-9);
    }

    // Test large salary boundary values.
    @Test
    void testLargeSalaryBoundary() {
        EmployeePayrollModel employee = new EmployeePayrollModel("Director", 9_999_999_999.95);
        assertEquals(9_999_999_999.95, employee.getSalary(), 1e-6);

        employee.setSalary(Double.MAX_VALUE);
        assertEquals(Double.MAX_VALUE, employee.getSalary());
    }

    // Test null, empty, and whitespace-only name values.
    @Test
    void testNullAndEmptyNameValues() {
        EmployeePayrollModel employee = new EmployeePayrollModel(null, 4200.0);
        assertNull(employee.getName());
        assertEquals(4200.0, employee.getSalary());

        employee.setName("");
        assertEquals("", employee.getName());

        employee.setName("   ");
        assertEquals("   ", employee.getName());
    }
}
