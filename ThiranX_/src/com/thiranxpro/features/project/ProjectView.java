package com.thiranxpro.features.project;

import com.thiranxpro.data.dto.Employee;
import com.thiranxpro.data.dto.Project;
import com.thiranxpro.util.ConsoleInput;

import java.util.List;
import java.util.Scanner;

public class ProjectView {

    private final Employee manager;
    private final ProjectModel projectModel;
    private final Scanner scanner;

    public ProjectView(Employee manager) {
        this.manager = manager;
        this.projectModel = new ProjectModel(this);
        this.scanner = ConsoleInput.getScanner();
    }

    public void init() {
        while (true) {
            System.out.println();
            System.out.println("Project Management");
            System.out.println("1. List My Projects");
            System.out.println("2. Create New Project");
            System.out.println("3. Back");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    listProjects();
                    break;
                case "2":
                    createProject();
                    break;
                case "3":
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void listProjects() {
        List<Project> projects = projectModel.getProjects(manager.getId());
        if (projects.isEmpty()) {
            System.out.println("No projects found.");
            return;
        }
        System.out.println("\nYour Projects:");
        for (Project p : projects) {
            System.out.println("ID: " + p.getId() + " | Name: " + p.getName() + " | Description: " + p.getDescription());
        }
    }

    private void createProject() {
        System.out.print("Enter project name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter project description: ");
        String description = scanner.nextLine().trim();

        Project project = new Project();
        project.setName(name);
        project.setDescription(description);
        project.setManagerId(manager.getId());

        projectModel.createProject(project);
    }

    void onProjectCreated(Project project) {
        System.out.println("Project created successfully! ID: " + project.getId());
    }

    void onProjectCreationFailed(String message) {
        System.out.println("Failed to create project: " + message);
    }
}
