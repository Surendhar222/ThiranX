package com.thiranxpro.features.task.list;

import com.thiranxpro.data.dto.Employee;
import com.thiranxpro.data.dto.Task;
import com.thiranxpro.features.task.detail.TaskDetailView;
import com.thiranxpro.util.ConsoleInput;

import java.util.List;
import java.util.Scanner;

public class TaskListView {

    private final Employee employee;
    private final TaskListModel taskListModel;
    private final Scanner scanner;

    public TaskListView(Employee employee) {
        this.employee = employee;
        this.taskListModel = new TaskListModel(this);
        this.scanner = ConsoleInput.getScanner();
    }

    public void init() {
        System.out.println();
        System.out.println("Tasks List");

        List<Task> assignedTasks = taskListModel.getTasksAssignedTo(employee.getId());
        List<Task> createdTasks = null;
        if (employee.getRole() == Employee.Role.MANAGER) {
            createdTasks = taskListModel.getTasksCreatedBy(employee.getId());
        }

        if (assignedTasks.isEmpty() && (createdTasks == null || createdTasks.isEmpty())) {
            System.out.println("No tasks found.");
            return;
        }

        if (!assignedTasks.isEmpty()) {
            System.out.println("\nTasks Assigned to You:");
            printTasks(assignedTasks);
        }

        if (createdTasks != null && !createdTasks.isEmpty()) {
            System.out.println("\nTasks Created by You:");
            printTasks(createdTasks);
        }

        System.out.print("\nEnter Task ID to view details (or 0 to go back): ");
        String input = scanner.nextLine().trim();
        if (!"0".equals(input)) {
            try {
                Long taskId = Long.parseLong(input);
                new TaskDetailView(employee, taskId).init();
            } catch (NumberFormatException e) {
                System.out.println("Invalid ID.");
            }
        }
    }

    private void printTasks(List<Task> tasks) {
        System.out.println(String.format("%-5s | %-20s | %-12s | %-10s", "ID", "Title", "Status", "Priority"));
        System.out.println("------------------------------------------------------------");
        for (Task t : tasks) {
            System.out.println(String.format("%-5d | %-20s | %-12s | %-10s",
                    t.getId(),
                    t.getTitle().length() > 20 ? t.getTitle().substring(0, 17) + "..." : t.getTitle(),
                    t.getStatus(),
                    t.getPriority()));
        }
    }
}
