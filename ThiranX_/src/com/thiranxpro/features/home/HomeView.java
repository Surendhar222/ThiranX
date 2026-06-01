package com.thiranxpro.features.home;

import com.thiranxpro.data.dto.Employee;
import com.thiranxpro.features.employee.details.EmployeeDetailsView;
import com.thiranxpro.features.employee.reportee.ReporteeListView;
import com.thiranxpro.features.notification.NotificationView;
import com.thiranxpro.features.project.ProjectView;
import com.thiranxpro.features.task.assign.TaskAssignView;
import com.thiranxpro.features.task.create.TaskCreateView;
import com.thiranxpro.features.task.list.TaskListView;
import com.thiranxpro.features.task.team.TeamStatusView;
import com.thiranxpro.util.ConsoleInput;

import java.util.Scanner;

public class HomeView {

    private final Employee employee;
    private final HomeModel homeModel;
    private final Scanner scanner;

    public HomeView(Employee employee) {
        this.employee = employee;
        this.homeModel = new HomeModel(this);
        this.scanner = ConsoleInput.getScanner();
    }

    public void init() {
        while (true) {
            System.out.println();
            System.out.println("ThiranX Pro - Home");
            System.out.println("Logged in as: " + employee.getName() + " (" + employee.getRole() + ")");
            System.out.println("-----------------------------------");
            System.out.println("1. My Tasks");
            System.out.println("2. Notifications");
            System.out.println("3. Profile Details");

            if (employee.getRole() == Employee.Role.MANAGER) {
                System.out.println("4. Create Task");
                System.out.println("5. My Direct Reports");
                System.out.println("6. Team Status");
                System.out.println("7. Assign Task");
                System.out.println("8. Project Management");
                System.out.println("9. Logout");
            } else {
                System.out.println("4. Logout");
            }

            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            if (employee.getRole() == Employee.Role.MANAGER) {
                switch (choice) {
                    case "1":
                        new TaskListView(employee).init();
                        break;
                    case "2":
                        new NotificationView(employee).init();
                        break;
                    case "3":
                        new EmployeeDetailsView(employee).init();
                        break;
                    case "4":
                        new TaskCreateView(employee).init();
                        break;
                    case "5":
                        new ReporteeListView(employee).init();
                        break;
                    case "6":
                        new TeamStatusView(employee).init();
                        break;
                    case "7":
                        new TaskAssignView(employee).init();
                        break;
                    case "8":
                        new ProjectView(employee).init();
                        break;
                    case "9":
                        System.out.println("Logging out...");
                        return;
                    default:
                        System.out.println("Invalid option.");
                }
            } else {
                switch (choice) {
                    case "1":
                        new TaskListView(employee).init();
                        break;
                    case "2":
                        new NotificationView(employee).init();
                        break;
                    case "3":
                        new EmployeeDetailsView(employee).init();
                        break;
                    case "4":
                        System.out.println("Logging out...");
                        return;
                    default:
                        System.out.println("Invalid option.");
                }
            }
        }
    }
}
