package com.thiranx.features.signin;

import com.thiranx.data.dto.Employee;
import com.thiranx.data.dto.LoginRequest;
import com.thiranx.features.home.HomeView;
import com.thiranx.features.signup.SignUpView;
import com.thiranx.util.ConsoleInput;

import java.util.Scanner;

public class SignInView {

    private final SignInModel signInModel;
    private final Scanner scanner;
    private boolean authenticated;

    public SignInView() {
        this.signInModel = new SignInModel(this);
        this.scanner = ConsoleInput.getScanner();
        this.authenticated = false;
    }

    public void init() {
        System.out.println();
        System.out.println("Sign in to ThiranX");

        for (; !authenticated; ) {
            promptAndAuthenticate();
            if (authenticated) return;
            if (!promptPostFailureAction()) return;
        }
    }

    private void promptAndAuthenticate() {
        System.out.print("Enter your email: ");
        String mail = scanner.nextLine();
        System.out.print("Enter your password: ");
        String pass = scanner.nextLine();

        LoginRequest req = new LoginRequest();
        req.setEmail(mail == null ? null : mail.trim());
        req.setPassword(pass);

        signInModel.authenticate(req);
    }

    private boolean promptPostFailureAction() {
        for (; ; ) {
            System.out.println();
            System.out.println("1. Retry");
            System.out.println("2. Sign Up");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");
            String opt = scanner.nextLine().trim();
            switch (opt) {
                case "1":
                    return true;
                case "2":
                    new SignUpView().init();
                    return false;
                case "3":
                    System.out.println("Thank you for using ThiranX");
                    System.exit(0);
                    return false;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    void onSignInSuccessful(Employee emp) {
        authenticated = true;
        System.out.println("Welcome, " + emp.getName());
        new HomeView(emp).init();
    }

    void onSignInFailed(String message) {
        System.out.println(message);
    }

    void showErrorMessage(String message) {
        System.out.println(message);
    }
}
