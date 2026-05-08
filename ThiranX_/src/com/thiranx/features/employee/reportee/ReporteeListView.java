package com.thiranx.features.employee.reportee;

import com.thiranx.data.dto.Employee;
import com.thiranx.util.ConsoleInput;

import java.util.List;
import java.util.Scanner;

public class ReporteeListView {

    private final ReporteeListModel reporteeListModel;
    private final Scanner scanner;
    private final Employee manager;

    public ReporteeListView(Employee manager) {
        this.reporteeListModel = new ReporteeListModel(this);
        this.scanner = ConsoleInput.getScanner();
        this.manager = manager;
    }

    public void init() {
        System.out.println();
        System.out.println("My Reportees");
        Long managerId = (manager == null) ? null : manager.getId();
        List<Employee> results = reporteeListModel.getReportees(managerId);
        if (results.isEmpty()) {
            System.out.println("You have no reporting employees.");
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
