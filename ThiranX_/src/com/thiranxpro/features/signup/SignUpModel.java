package com.thiranxpro.features.signup;

import com.thiranxpro.data.dto.Employee;
import com.thiranxpro.data.repository.ThiranXProDB;

import java.util.regex.Pattern;

class SignUpModel {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final SignUpView signUpView;

    SignUpModel(SignUpView signUpView) {
        this.signUpView = signUpView;
    }

    java.util.List<Employee> getActiveManagers() {
        return ThiranXProDB.getInstance().getActiveManagers();
    }

    String validateEmail(String email) {
        if (email == null || !EMAIL_PATTERN.matcher(email).matches())
            return "Valid email is required";
        if (ThiranXProDB.getInstance().getEmployeeByEmail(email) != null) {
            return "Email already exists";
        }
        return null;
    }

    void register(Employee employee) {
        Employee registered = ThiranXProDB.getInstance().addEmployee(employee);
        if (registered != null) {
            signUpView.onSignUpSuccessful(registered);
        } else {
            signUpView.onSignUpFailed("Unknown error occurred");
        }
    }

    private String validate(Employee employee) {
        if (employee.getName() == null || employee.getName().isEmpty()) return "Name is required";
        if (employee.getEmail() == null || !EMAIL_PATTERN.matcher(employee.getEmail()).matches())
            return "Valid email is required";
        if (employee.getPassword() == null || employee.getPassword().length() < 6)
            return "Password must be at least 6 characters";
        if (employee.getDob() == null) return "Valid date of birth is required";
        return null;
    }
}
