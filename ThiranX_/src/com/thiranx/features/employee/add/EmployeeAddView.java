package com.thiranx.features.employee.add;

import com.thiranx.data.dto.Employee;
import com.thiranx.util.ConsoleInput;

import java.util.Scanner;

public class EmployeeAddView {

    private final EmployeeAddModel employeeAddModel;
    private final Scanner scanner;
    private final Employee currentManager;

    public EmployeeAddView(Employee currentManager) {
        this.employeeAddModel = new EmployeeAddModel(this);
        this.scanner = ConsoleInput.getScanner();
        this.currentManager = currentManager;
    }

    public void init() {
        System.out.println();
        System.out.println("Add a new employee");

        boolean firstEmployee = employeeAddModel.isFirstEmployee();

        String name = readName();
        String email = readEmail();
        String password = readPassword();
        String mobile = readMobileNo();
        Long dob = readDOB();
        Employee.Role role;
        Long reportingTo;
        if (firstEmployee) {
            System.out.println("As the first user in the system, this employee will be registered as a Manager.");
            role = Employee.Role.MANAGER;
            reportingTo = null;
        } else {
            role = readRole();
            reportingTo = employeeAddModel.needsReportingManager(role)
                    ? (currentManager == null ? null : currentManager.getId())
                    : null;
        }

        employeeAddModel.addEmployee(name, email, password, mobile, dob, role, reportingTo);
    }

    private String readName() {
        for (;;) {
            System.out.print("Enter full name: ");
            String input = scanner.nextLine();
            String error = employeeAddModel.validateName(input);
            if (error == null) return input.trim();
            System.out.println(error);
        }
    }

    private String readEmail() {
        for (;;) {
            System.out.print("Enter email: ");
            String input = scanner.nextLine();
            String error = employeeAddModel.validateEmail(input);
            if (error == null) return input.trim();
            System.out.println(error);
        }
    }

    private String readPassword() {
        for (;;) {
            System.out.print("Enter password (minimum 8 characters with letters and numbers): ");
            String input = scanner.nextLine();
            String error = employeeAddModel.validatePassword(input);
            if (error != null) {
                System.out.println(error);
                continue;
            }
            System.out.print("Confirm password: ");
            String confirm = scanner.nextLine();
            String confirmError = employeeAddModel.validateConfirmPassword(input, confirm);
            if (confirmError != null) {
                System.out.println(confirmError);
                continue;
            }
            return input;
        }
    }

    private String readMobileNo() {
        for (;;) {
            System.out.print("Enter 10 digit mobile number: ");
            String input = scanner.nextLine();
            String error = employeeAddModel.validateMobile(input);
            if (error == null) return input.trim();
            System.out.println(error);
        }
    }

    private Long readDOB() {
        for (;;) {
            System.out.print("Enter date of birth (dd-MM-yyyy): ");
            String input = scanner.nextLine();
            Long dob = employeeAddModel.parseDateOfBirth(input);
            if (dob != null) return dob;
            System.out.println("Enter a valid date. Employee must be at least 18 years old.");
        }
    }

    private Employee.Role readRole() {
        for (;;) {
            System.out.println("Select role:");
            System.out.println("1. Manager");
            System.out.println("2. Employee");
            System.out.print("Choose an option: ");
            String input = scanner.nextLine();
            Employee.Role role = employeeAddModel.parseRole(input);
            if (role != null) return role;
            System.out.println("Select a valid role.");
        }
    }

    void onEmployeeAdded(Employee emp) {
        System.out.println();
        System.out.println("Employee added successfully.");
        System.out.println("Employee id: " + emp.getEmployeeId());
    }

    void onEmployeeAddFailed(String message) {
        System.out.println(message);
    }
}
