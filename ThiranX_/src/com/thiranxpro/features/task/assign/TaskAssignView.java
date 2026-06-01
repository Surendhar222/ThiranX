package com.thiranxpro.features.task.assign;

import com.thiranxpro.data.dto.Employee;
import com.thiranxpro.data.dto.Task;
import com.thiranxpro.util.ConsoleInput;
import com.thiranxpro.util.ParseHelper;

import java.util.List;
import java.util.Scanner;

public class TaskAssignView {

    private final Employee manager;
    private final TaskAssignModel taskAssignModel;
    private final Scanner scanner;

    public TaskAssignView(Employee manager) {
        this.manager = manager;
        this.taskAssignModel = new TaskAssignModel(this);
        this.scanner = ConsoleInput.getScanner();
    }

    public void init() {
        while (true) {
            System.out.println("\n--- Assign Tasks ---");
            List<Task> tasks = taskAssignModel.getTasksCreatedBy(manager.getId());
            
            if (tasks.isEmpty()) {
                System.out.println("No tasks found created by you.");
                return;
            }

            System.out.println(String.format("%-5s | %-20s | %-15s", "ID", "Title", "Assigned To"));
            System.out.println("--------------------------------------------");
            for (Task t : tasks) {
                String assignedName = "Unassigned";
                if (t.getAssignedTo() != null) {
                    assignedName = "ID: " + t.getAssignedTo(); 
                }
                System.out.println(String.format("%-5d | %-20s | %-15s", 
                    t.getId(), 
                    t.getTitle().length() > 20 ? t.getTitle().substring(0, 17) + "..." : t.getTitle(),
                    assignedName));
            }

            System.out.print("\nEnter Task ID to assign (or 0 to back): ");
            Long taskId = ParseHelper.parseLong(scanner.nextLine());
            if (taskId == null || taskId == 0) return;

            Task selectedTask = null;
            for (Task t : tasks) {
                if (t.getId().equals(taskId)) {
                    selectedTask = t;
                    break;
                }
            }

            if (selectedTask == null) {
                System.out.println("Invalid Task ID.");
                continue;
            }

            assignToEmployee(selectedTask);
        }
    }

    private void assignToEmployee(Task task) {
        List<Employee> employees = taskAssignModel.getEligibleEmployees(manager.getId());
        if (employees.isEmpty()) {
            System.out.println("No employees available to assign.");
            return;
        }

        System.out.println("\nSelect Employee to assign:");
        for (int i = 0; i < employees.size(); i++) {
            System.out.println((i + 1) + ". " + employees.get(i).getName() + " (" + employees.get(i).getEmployeeId() + ")");
        }
        System.out.print("Choose employee: ");
        Integer choice = ParseHelper.parseNonNegativeInt(scanner.nextLine());
        if (choice != null && choice > 0 && choice <= employees.size()) {
            taskAssignModel.assignTask(task, employees.get(choice - 1).getId());
        }
    }

    void onTaskAssigned() {
        System.out.println("Task assigned successfully!");
    }

    void onTaskAssignmentFailed(String message) {
        System.out.println("Assignment failed: " + message);
    }
}
