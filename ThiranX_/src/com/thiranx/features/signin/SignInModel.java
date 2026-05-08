package com.thiranx.features.signin;

import com.thiranx.data.dto.Employee;
import com.thiranx.data.dto.LoginRequest;
import com.thiranx.data.repository.ThiranXDB;

import java.util.regex.Pattern;

class SignInModel {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final SignInView signInView;

    SignInModel(SignInView signInView) {
        this.signInView = signInView;
    }

    String validateEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return "Email cannot be empty";
        }
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            return "Enter a valid email address";
        }
        return null;
    }

    String validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            return "Password cannot be empty";
        }
        return null;
    }

    void authenticate(LoginRequest req) {
        if (req == null) {
            signInView.onSignInFailed("Invalid email or password");
            return;
        }
        String eErr = validateEmail(req.getEmail());
        if (eErr != null) {
            signInView.onSignInFailed(eErr);
            return;
        }
        String pErr = validatePassword(req.getPassword());
        if (pErr != null) {
            signInView.onSignInFailed(pErr);
            return;
        }

        Employee emp = ThiranXDB.getInstance().verifyEmployee(
                req.getEmail(), req.getPassword());
        if (emp == null) {
            signInView.onSignInFailed("Invalid email or password");
            return;
        }
        if (emp.getStatus() == Employee.EmployeeStatus.INACTIVE) {
            signInView.onSignInFailed("Your account is not active. Contact your administrator.");
            return;
        }
        signInView.onSignInSuccessful(emp);
    }
}
