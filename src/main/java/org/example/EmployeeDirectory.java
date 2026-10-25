package org.example;

import java.util.ArrayList;
import java.util.List;

/**
 * Registered employees. Employees are stored by employee id so their clothing
 * allowance can be found without creating a new employee object.
 */
public class EmployeeDirectory {
    private final List<Employee> employees;

    /**
     * Creates an empty employee directory.
     */
    public EmployeeDirectory() {
        employees = new ArrayList<>();
    }

    /**
     * Registers an employee.
     *
     * @param employee - employee to register
     */
    public void registerEmployee(Employee employee) {
        validateEmployee(employee);
        validateEmployeeIdIsNew(employee);
        employees.add(employee);
    } //registerEmployee

    /**
     * Returns every registered employee.
     *
     * @return - registered employees
     */
    public List<Employee> getEmployees() {
        return List.copyOf(employees);
    } //getEmployees

    /**
     * Finds a registered employee by employee id.
     *
     * @param employeeId - employee id
     * @return - matching employee
     */
    public Employee findByEmployeeId(int employeeId) {
        return findRequiredEmployee(employeeId);
    } //findByEmployeeId

    /**
     * Returns a registered employee's allowance balance in cents.
     *
     * @param employeeId - employee id
     * @return - allowance balance in cents
     */
    public int getAllowanceBalance(int employeeId) {
        return findByEmployeeId(employeeId).getEmployeeAccount().getAccountBalance();
    } //getAllowanceBalance

    /**
     * Checks that the employee exists.
     *
     * @param employee - employee to register
     */
    private void validateEmployee(Employee employee) {
        if (employee == null) {
            throw new IllegalArgumentException("Employee cannot be null");
        }
    } //validateEmployee

    /**
     * Checks that the employee id is not already registered.
     *
     * @param employee - employee to register
     */
    private void validateEmployeeIdIsNew(Employee employee) {
        if (containsEmployeeId(employee.getEmployeeId())) {
            throw new IllegalArgumentException("Employee id is already registered");
        }
    } //validateEmployeeIdIsNew

    /**
     * Finds an employee and reports a missing id.
     *
     * @param employeeId - employee id
     * @return - matching employee
     */
    private Employee findRequiredEmployee(int employeeId) {
        for (int i = 0; i < employees.size(); i++) {
            Employee employee = employees.get(i);
            if (employee.getEmployeeId() == employeeId) {
                return employee;
            }
        }
        throw new IllegalArgumentException("Employee cannot be found");
    } //findRequiredEmployee

    /**
     * Checks whether an employee id is already registered.
     *
     * @param employeeId - employee id
     * @return - true when the id is already registered
     */
    private boolean containsEmployeeId(int employeeId) {
        for (int i = 0; i < employees.size(); i++) {
            if (employees.get(i).getEmployeeId() == employeeId) {
                return true;
            }
        }
        return false;
    } //containsEmployeeId
}
