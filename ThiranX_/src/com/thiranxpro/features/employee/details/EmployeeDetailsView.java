package com.thiranxpro.features.employee.details;

import com.thiranxpro.data.dto.Employee;
import com.thiranxpro.util.ParseHelper;

public class EmployeeDetailsView {

    private final Employee employee;

    public EmployeeDetailsView(Employee employee) {
        this.employee = employee;
    }

    public void init() {
        System.out.println("\n--- Profile Details ---");
        System.out.println("ID: " + employee.getEmployeeId());
        System.out.println("Name: " + employee.getName());
        System.out.println("Email: " + employee.getEmail());
        System.out.println("Mobile: " + employee.getMobileNo());
        System.out.println("DOB: " + ParseHelper.formatDate(employee.getDob()));
        System.out.println("Role: " + employee.getRole());
        System.out.println("------------------------");
    }
}
