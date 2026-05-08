package com.thiranx.features.signup;

import com.thiranx.data.dto.Employee;
import com.thiranx.features.signin.SignInView;
import com.thiranx.util.ConsoleInput;
import com.thiranx.util.ParseHelper;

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
        startSignUp();
    }

    private void startSignUp() {
        System.out.println();
        System.out.println("Create your ThiranX account");

        boolean firstEmployee = signUpModel.isFirstEmployee();

        String fullName = readName();
        String mail = readEmail();
        String pass = readPassword();
        String phone = readMobile();
        Long bDay = readDOB();
        Employee.Role jobRole;
        Long bossId;
        if (firstEmployee) {
            System.out.println("As the first user in the system, you will be registered as a Manager.");
            jobRole = Employee.Role.MANAGER;
            bossId = null;
        } else {
            jobRole = readRole();
            bossId = (jobRole == Employee.Role.EMPLOYEE) ? promptReportingManager() : null;
        }

        signUpModel.registerEmployee(fullName, mail, pass, phone, bDay, jobRole, bossId);
    }

    private String readName() {
        for (; ; ) {
            System.out.print("Enter your full name: ");
            String text = scanner.nextLine();
            String errMsg = signUpModel.validateName(text);
            if (errMsg == null) return text.trim();
            showErrorMessage(errMsg);
        }
    }

    private String readEmail() {
        for (; ; ) {
            System.out.print("Enter your email: ");
            String text = scanner.nextLine();
            String errMsg = signUpModel.validateEmail(text);
            if (errMsg == null) return text.trim();
            showErrorMessage(errMsg);
        }
    }

    private String readPassword() {
        for (; ; ) {
            System.out.print("Enter password (minimum 8 characters with letters and numbers): ");
            String text = scanner.nextLine();
            String errMsg = signUpModel.validatePassword(text);
            if (errMsg != null) {
                showErrorMessage(errMsg);
                continue;
            }
            System.out.print("Confirm password: ");
            String check = scanner.nextLine();
            String checkErr = signUpModel.validateConfirmPassword(text, check);
            if (checkErr != null) {
                showErrorMessage(checkErr);
                continue;
            }
            return text;
        }
    }

    private String readMobile() {
        for (; ; ) {
            System.out.print("Enter your 10 digit mobile number: ");
            String text = scanner.nextLine();
            String errMsg = signUpModel.validateMobile(text);
            if (errMsg == null) return text.trim();
            showErrorMessage(errMsg);
        }
    }

    private Long readDOB() {
        for (; ; ) {
            System.out.print("Enter your date of birth (dd-MM-yyyy): ");
            String text = scanner.nextLine();
            Long bDay = signUpModel.parseDateOfBirth(text);
            if (bDay != null) return bDay;
            showErrorMessage("Enter a valid date. You must be at least 18 years old.");
        }
    }

    private Employee.Role readRole() {
        for (; ; ) {
            System.out.println("Select your role:");
            System.out.println("1. Manager");
            System.out.println("2. Employee");
            System.out.print("Choose an option: ");
            String text = scanner.nextLine();
            Employee.Role jobRole = signUpModel.parseRole(text);
            if (jobRole != null) return jobRole;
            showErrorMessage("Select a valid role.");
        }
    }

    private Long promptReportingManager() {
        List<Employee> leaders = signUpModel.getActiveManagers();
        if (leaders.isEmpty()) {
            System.out.println("No manager is available yet. You can update your reporting manager later.");
            return null;
        }
        for (; ; ) {
            System.out.println("Select your reporting manager:");
            for (int idx = 0; idx < leaders.size(); idx++) {
                Employee lead = leaders.get(idx);
                System.out.println((idx + 1) + ". " + lead.getName() + " (" + lead.getEmployeeId() + ")");
            }
            System.out.print("Choose an option: ");
            Integer pos = ParseHelper.parseNonNegativeInt(scanner.nextLine());
            if (pos != null && pos >= 1 && pos <= leaders.size()) {
                return leaders.get(pos - 1).getId();
            }
            showErrorMessage("Select a valid option.");
        }
    }

    void onSignUpSuccessful(Employee staff) {
        System.out.println();
        System.out.println("Account created successfully.");
        System.out.println("Your employee id is " + staff.getEmployeeId() + ".");
        System.out.println("Please sign in to continue.");
        new SignInView().init();
    }

    void showErrorMessage(String errorMessage) {
        System.out.println(errorMessage);
    }
}
