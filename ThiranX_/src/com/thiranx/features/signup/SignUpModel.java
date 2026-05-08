package com.thiranx.features.signup;

import com.thiranx.data.dto.Employee;
import com.thiranx.data.repository.ThiranXDB;
import com.thiranx.util.ParseHelper;

import java.util.List;
import java.util.regex.Pattern;

class SignUpModel {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern MOBILE_PATTERN = Pattern.compile("^[6-9]\\d{9}$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[A-Za-z])(?=.*\\d).{8,}$");

    private static final int MIN_NAME_LENGTH = 3;
    private static final int MAX_NAME_LENGTH = 50;
    private static final int MIN_AGE_YEARS = 18;

    private final SignUpView signUpView;

    SignUpModel(SignUpView signUpView) {
        this.signUpView = signUpView;
    }

    String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return "Name cannot be empty";
        }
        String trimmed = name.trim();
        if (trimmed.length() < MIN_NAME_LENGTH || trimmed.length() > MAX_NAME_LENGTH) {
            return "Name must be between " + MIN_NAME_LENGTH + " and " + MAX_NAME_LENGTH + " characters";
        }
        return null;
    }

    String validateEmail(String mail) {
        if (mail == null || mail.trim().isEmpty()) {
            return "Email cannot be empty";
        }
        String clean = mail.trim();
        if (!EMAIL_PATTERN.matcher(clean).matches()) {
            return "Enter a valid email address";
        }
        if (ThiranXDB.getInstance().findEmployeeByEmail(clean) != null) {
            return "This email is already registered";
        }
        return null;
    }

    String validatePassword(String pass) {
        if (pass == null || pass.isEmpty()) {
            return "Password cannot be empty";
        }
        if (!PASSWORD_PATTERN.matcher(pass).matches()) {
            return "Password must be at least 8 characters and contain letters and numbers";
        }
        return null;
    }

    String validateConfirmPassword(String pass, String confirmPass) {
        if (confirmPass == null || !confirmPass.equals(pass)) {
            return "Passwords do not match";
        }
        return null;
    }

    String validateMobile(String phone) {
        if (phone == null || phone.trim().isEmpty()) {
            return "Mobile number cannot be empty";
        }
        if (!MOBILE_PATTERN.matcher(phone.trim()).matches()) {
            return "Enter a valid 10 digit mobile number";
        }
        return null;
    }

    Long parseDateOfBirth(String dateStr) {
        Long milliSecs = ParseHelper.parseDate(dateStr);
        if (milliSecs == null) return null;
        if (milliSecs >= System.currentTimeMillis()) return null;
        if (ParseHelper.calculateAgeYears(milliSecs) < MIN_AGE_YEARS) return null;
        return milliSecs;
    }

    Employee.Role parseRole(String opt) {
        if (opt == null) return null;
        String sel = opt.trim();
        if (sel.equals("1") || sel.equalsIgnoreCase("Manager")) return Employee.Role.MANAGER;
        if (sel.equals("2") || sel.equalsIgnoreCase("Employee")) return Employee.Role.EMPLOYEE;
        return null;
    }

    boolean isFirstEmployee() {
        return ThiranXDB.getInstance().fetchAllEmployees().isEmpty();
    }


    List<Employee> getActiveManagers() {
        return ThiranXDB.getInstance().fetchActiveManagers();
    }

    void registerEmployee(String fullName, String mail, String pass,
                          String phone, Long bDay, Employee.Role jobRole,
                          Long bossId) {
        Employee staff = new Employee();
        staff.setName(fullName.trim());
        staff.setEmail(mail.trim());
        staff.setPassword(pass);
        staff.setMobileNo(phone.trim());
        staff.setDob(bDay);
        staff.setRole(jobRole);
        staff.setReportingTo(bossId);
        staff.setStatus(Employee.EmployeeStatus.ACTIVE);

        Employee record = ThiranXDB.getInstance().insertEmployee(staff);
        if (record == null) {
            signUpView.showErrorMessage("Could not create account. Please try again.");
            return;
        }
        signUpView.onSignUpSuccessful(record);
    }
}
