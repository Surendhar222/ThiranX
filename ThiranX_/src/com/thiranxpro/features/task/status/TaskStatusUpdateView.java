package com.thiranxpro.features.task.status;

import com.thiranxpro.data.dto.Employee;
import com.thiranxpro.data.dto.Task;
import com.thiranxpro.data.dto.TaskStatusHistory;
import com.thiranxpro.util.ConsoleInput;

import java.util.Scanner;

public class TaskStatusUpdateView {

    private final Employee employee;
    private final Task task;
    private final TaskStatusUpdateModel model;
    private final Scanner scanner;

    public TaskStatusUpdateView(Employee employee, Task task) {
        this.employee = employee;
        this.task = task;
        this.model = new TaskStatusUpdateModel(this);
        this.scanner = ConsoleInput.getScanner();
    }

    public void init() {
        System.out.println("\nUpdate Task Status");
        System.out.println("Current Status: " + task.getStatus());
        System.out.println("Select New Status:");
        Task.TaskStatus[] statuses = Task.TaskStatus.values();
        for (int i = 0; i < statuses.length; i++) {
            System.out.println((i + 1) + ". " + statuses[i]);
        }
        System.out.print("Choose an option: ");
        String choice = scanner.nextLine().trim();
        try {
            int idx = Integer.parseInt(choice) - 1;
            if (idx >= 0 && idx < statuses.length) {
                Task.TaskStatus newStatus = statuses[idx];
                System.out.print("Enter remarks: ");
                String remarks = scanner.nextLine().trim();
                model.updateStatus(task, newStatus, remarks, employee.getId());
            } else {
                System.out.println("Invalid choice.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
    }

    void onStatusUpdated() {
        System.out.println("Status updated successfully.");
    }
}
