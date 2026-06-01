package com.thiranxpro.features.signup;

import com.thiranxpro.data.dto.Employee;
import com.thiranxpro.features.signin.SignInView;
import com.thiranxpro.util.ConsoleInput;
import com.thiranxpro.util.ParseHelper;

import java.util.List;
import java.util.Scanner;

public class SignUpView {

    private final SignUpModel signUpModel;
    private final Scanner scanner;

    public SignUpView() {
        this.signUpModel = new SignUpModel(this);
        this.scanner = ConsoleInput.getScanner();
    }

    public void init() {
        System.out.println();
        System.out.println("Sign up for ThiranX Pro");

        Employee employee = new Employee();

        while (true) {
            System.out.print("Enter your name: ");
            String name = scanner.nextLine().trim();
            if (!name.isEmpty()) {
                employee.setName(name);
                break;
            }
            System.out.println("Error: Name is required.");
        }

        while (true) {
            System.out.print("Enter your email: ");
            String email = scanner.nextLine().trim();
            String error = signUpModel.validateEmail(email);
            if (error == null) {
                employee.setEmail(email);
                break;
            }
            System.out.println("Error: " + error);
        }

        while (true) {
            System.out.print("Enter your password: ");
            String password = scanner.nextLine();
            if (password.length() >= 6) {
                employee.setPassword(password);
                break;
            }
            System.out.println("Error: Password must be at least 6 characters.");
        }

        while (true) {
            System.out.print("Enter your mobile number (10 digits): ");
            String mobile = scanner.nextLine().trim();
            if (mobile.matches("\\d{10}")) {
                employee.setMobileNo(mobile);
                break;
            }
            System.out.println("Error: Mobile number must be 10 digits.");
        }

        while (true) {
            System.out.print("Enter your date of birth (dd-mm-yyyy): ");
            Long dob = ParseHelper.parseDate(scanner.nextLine());
            if (dob != null) {
                employee.setDob(dob);
                break;
            }
            System.out.println("Error: Valid date of birth (dd-mm-yyyy) is required.");
        }

        System.out.println("Choose your role:");
        System.out.println("1. Manager");
        System.out.println("2. Employee");
        System.out.print("Choose an option: ");
        String roleChoice = scanner.nextLine().trim();
        if ("1".equals(roleChoice)) {
            employee.setRole(Employee.Role.MANAGER);
        } else {
            employee.setRole(Employee.Role.EMPLOYEE);
        }

        // Add reporting manager selection
        List<Employee> managers = signUpModel.getActiveManagers();
        if (!managers.isEmpty()) {
            System.out.println("\nSelect your reporting manager (Optional, enter 0 to skip):");
            for (int i = 0; i < managers.size(); i++) {
                System.out.println((i + 1) + ". " + managers.get(i).getName() + " (" + managers.get(i).getEmployeeId() + ")");
            }
            System.out.print("Choose manager: ");
            Integer choice = ParseHelper.parseNonNegativeInt(scanner.nextLine());
            if (choice != null && choice > 0 && choice <= managers.size()) {
                employee.setReportingTo(managers.get(choice - 1).getId());
            }
        }

        signUpModel.register(employee);
    }

    void onSignUpSuccessful(Employee employee) {
        System.out.println("Registration successful! Your employee ID is: " + employee.getEmployeeId());
        new SignInView().init();
    }

    void onSignUpFailed(String message) {
        System.out.println("Registration failed: " + message);
    }
}
