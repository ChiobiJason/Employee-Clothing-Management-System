package org.example;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EmployeeDirectoryTest {

    @Test
    void registerEmployeeMakesTheEmployeeAndAllowanceAvailable() {
        EmployeeDirectory directory = new EmployeeDirectory();
        Employee employee = new Employee("Jane", "Doe", 101);

        directory.registerEmployee(employee);

        assertEquals(List.of(employee), directory.getEmployees());
        assertEquals(employee, directory.findByEmployeeId(101));
        assertEquals(4000, directory.getAllowanceBalance(101));
    }

    @Test
    void allowanceBalanceFollowsAccountDeductions() {
        EmployeeDirectory directory = new EmployeeDirectory();
        Employee employee = new Employee("Jane", "Doe", 101);
        directory.registerEmployee(employee);

        employee.getEmployeeAccount().deductAllowance(1500);

        assertEquals(2500, directory.getAllowanceBalance(101));
    }

    @Test
    void directoryRejectsMissingAndDuplicateEmployees() {
        EmployeeDirectory directory = new EmployeeDirectory();
        directory.registerEmployee(new Employee("Jane", "Doe", 101));

        assertThrows(IllegalArgumentException.class, () -> directory.registerEmployee(null));
        assertThrows(IllegalArgumentException.class,
                () -> directory.registerEmployee(new Employee("John", "Smith", 101)));
        assertThrows(IllegalArgumentException.class, () -> directory.findByEmployeeId(102));
        assertThrows(IllegalArgumentException.class, () -> directory.getAllowanceBalance(102));
        assertEquals(1, directory.getEmployees().size());
    }

    @Test
    void employeeListCannotBeModified() {
        EmployeeDirectory directory = new EmployeeDirectory();
        directory.registerEmployee(new Employee("Jane", "Doe", 101));

        assertThrows(UnsupportedOperationException.class, () -> directory.getEmployees().clear());
    }
}
