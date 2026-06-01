package com.thiranxpro.features.employee.reportee;

import com.thiranxpro.data.dto.Employee;
import com.thiranxpro.data.repository.ThiranXProDB;

import java.util.List;

public class ReporteeListView {

    private final Employee manager;

    public ReporteeListView(Employee manager) {
        this.manager = manager;
    }

    public void init() {
        System.out.println("\n--- Your Direct Reports ---");
        List<Employee> reports = ThiranXProDB.getInstance().getDirectReports(manager.getId());
        if (reports.isEmpty()) {
            System.out.println("No direct reports.");
        } else {
            for (Employee e : reports) {
                System.out.println("ID: " + e.getEmployeeId() + " | Name: " + e.getName() + " | Email: " + e.getEmail());
            }
        }
        System.out.println("---------------------------");
    }
}
