package com.thiranx.features.employee;

import com.thiranx.data.dto.Employee;
import com.thiranx.util.ConsoleInput;

import java.util.List;
import java.util.Scanner;

public class EmployeeListView {

    private final EmployeeListModel employeeListModel;
    private final Scanner scanner;

    public EmployeeListView() {
        this.employeeListModel = new EmployeeListModel(this);
        this.scanner = ConsoleInput.getScanner();
    }

    public void init() {
        List<Employee> results = employeeListModel.getAllEmployees();
        System.out.println();
        System.out.println("All Employees");
        if (results.isEmpty()) {
            System.out.println("No employees yet.");
        } else {
            System.out.println("#   Employee Id   Name                        Email                           Role      Status");
            for (int idx = 0; idx < results.size(); idx++) {
                Employee emp = results.get(idx);
                String str = String.format(
                        "%-3d %-13s %-27s %-31s %-9s %s",
                        (idx + 1),
                        safe(emp.getEmployeeId()),
                        truncate(safe(emp.getName()), 27),
                        truncate(safe(emp.getEmail()), 31),
                        emp.getRole() == null ? "-" : emp.getRole().name(),
                        emp.getStatus() == null ? "-" : emp.getStatus().name());
                System.out.println(str);
            }
        }
        System.out.print("Press Enter to return: ");
        scanner.nextLine();
    }

    private String safe(String value) {
        return value == null ? "-" : value;
    }

    private String truncate(String value, int max) {
        if (value.length() <= max) return value;
        return value.substring(0, max - 1) + "~";
    }
}
