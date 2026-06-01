package com.thiranxpro.features.task.create;

import com.thiranxpro.data.dto.Employee;
import com.thiranxpro.data.dto.Project;
import com.thiranxpro.data.dto.Task;
import com.thiranxpro.util.ConsoleInput;
import com.thiranxpro.util.ParseHelper;

import java.util.List;
import java.util.Scanner;

public class TaskCreateView {

    private final Employee manager;
    private final TaskCreateModel taskCreateModel;
    private final Scanner scanner;

    public TaskCreateView(Employee manager) {
        this.manager = manager;
        this.taskCreateModel = new TaskCreateModel(this);
        this.scanner = ConsoleInput.getScanner();
    }

    public void init() {
        System.out.println();
        System.out.println("Create New Task");

        Task task = new Task();
        task.setAssignedBy(manager.getId());

        while (true) {
            System.out.print("Enter task title: ");
            String title = scanner.nextLine().trim();
            if (!title.isEmpty()) {
                task.setTitle(title);
                break;
            }
            System.out.println("Error: Title is required.");
        }

        System.out.print("Enter task description: ");
        task.setDescription(scanner.nextLine().trim());

        System.out.println("Select Priority:");
        System.out.println("1. P1 (High)");
        System.out.println("2. P2 (Medium)");
        System.out.println("3. P3 (Low)");
        System.out.print("Choose priority (1-3): ");
        String pChoice = scanner.nextLine().trim();
        switch (pChoice) {
            case "1": task.setPriority(Task.Priority.P1); break;
            case "2": task.setPriority(Task.Priority.P2); break;
            default: task.setPriority(Task.Priority.P3); break;
        }

        System.out.print("Enter due date (dd-mm-yyyy): ");
        task.setDueDate(ParseHelper.parseDate(scanner.nextLine()));

        // Assign to employee
        List<Employee> employees = taskCreateModel.getActiveEmployees(manager.getId());
        if (!employees.isEmpty()) {
            System.out.println("Assign to (Optional, enter 0 to skip):");
            for (int i = 0; i < employees.size(); i++) {
                System.out.println((i + 1) + ". " + employees.get(i).getName() + " (" + employees.get(i).getEmployeeId() + ")");
            }
            System.out.print("Choose employee: ");
            Integer empIdx = ParseHelper.parseNonNegativeInt(scanner.nextLine());
            if (empIdx != null && empIdx > 0 && empIdx <= employees.size()) {
                task.setAssignedTo(employees.get(empIdx - 1).getId());
            }
        }

        // Project selection
        List<Project> projects = taskCreateModel.getProjects(manager.getId());
        if (!projects.isEmpty()) {
            System.out.println("Select a Project (Optional, enter 0 to skip):");
            for (int i = 0; i < projects.size(); i++) {
                System.out.println((i + 1) + ". " + projects.get(i).getName());
            }
            System.out.print("Choose project: ");
            Integer projIdx = ParseHelper.parseNonNegativeInt(scanner.nextLine());
            if (projIdx != null && projIdx > 0 && projIdx <= projects.size()) {
                task.setProjectId(projects.get(projIdx - 1).getId());
            }
        }

        taskCreateModel.createTask(task);
    }

    void onTaskCreated(Task task) {
        System.out.println("Task created successfully! ID: " + task.getId());
    }

    void onTaskCreationFailed(String message) {
        System.out.println("Failed to create task: " + message);
    }
}
