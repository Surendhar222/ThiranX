import com.thiranx.features.signin.SignInView;
import com.thiranx.features.signup.SignUpView;
import com.thiranx.util.ConsoleInput;

import java.util.Scanner;

public class Main {

    public static final int VERSION_NO = 2;
    public static final String VERSION_NAME = "1.0.0";

    public static void main(String[] args) {
        System.out.println("Welcome to ThiranX");
        System.out.println("Version " + VERSION_NAME);
        showLandingMenu();
    }

    private static void showLandingMenu() {
        Scanner scanner = ConsoleInput.getScanner();
        for (; ; ) {
            System.out.println();
            System.out.println("1. Sign Up");
            System.out.println("2. Sign In");
            System.out.println("3. Exit");
            System.out.print("Choose an option: ");
            String option = scanner.nextLine().trim();
            switch (option) {
                case "1":
                    new SignUpView().init();
                    break;
                case "2":
                    new SignInView().init();
                    break;
                case "3":
                    System.out.println("Thank you for using ThiranX");
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }
}