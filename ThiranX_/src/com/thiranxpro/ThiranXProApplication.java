package com.thiranxpro;

import com.thiranxpro.features.signin.SignInView;
import com.thiranxpro.features.signup.SignUpView;
import com.thiranxpro.util.ConsoleInput;

import java.util.Scanner;

class ThiranXProApplication {

    public static final String APP_NAME = "ThiranX Pro";
    public static final String VERSION = "1.0.0";

    public static void main(String[] args) {
        System.out.println("Welcome to " + APP_NAME);
        System.out.println("Version " + VERSION);
        showLandingMenu();
    }

    private static void showLandingMenu() {
        Scanner scanner = ConsoleInput.getScanner();
        while (true) {
            System.out.println();
            System.out.println("1. Sign Up");
            System.out.println("2. Sign In");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    new SignUpView().init();
                    break;
                case "2":
                    new SignInView().init();
                    break;
                case "3":
                    System.out.println("Thank you for using " + APP_NAME);
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }
}
