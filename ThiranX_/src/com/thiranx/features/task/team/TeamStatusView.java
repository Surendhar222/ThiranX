package com.thiranx.features.task.team;

import com.thiranx.data.dto.Employee;
import com.thiranx.data.dto.Task;
import com.thiranx.util.ConsoleInput;
import com.thiranx.util.ParseHelper;

import java.util.List;
import java.util.Scanner;

public class TeamStatusView {

    private final TeamStatusModel teamStatusModel;
    private final Scanner scanner;
    private final Employee manager;

    public TeamStatusView(Employee manager) {
        this.teamStatusModel = new TeamStatusModel(this);
        this.scanner = ConsoleInput.getScanner();
        this.manager = manager;
    }

    public void init() {
        System.out.println();
        System.out.println("Team Status");
        Long bossIdx = (manager == null) ? null : manager.getId();
        List<Employee> staffList = teamStatusModel.getDirectReports(bossIdx);
        if (staffList.isEmpty()) {
            System.out.println("You have no reporting employees.");
        } else {
            for (int i = 0; i < staffList.size(); i++) {
                Employee staff = staffList.get(i);
                System.out.println();
                System.out.println(staff.getName() + " (" + staff.getEmployeeId() + ")");
                List<Task> jobList = teamStatusModel.getTasksFor(staff.getId());
                if (jobList.isEmpty()) {
                    System.out.println("  No tasks assigned");
                } else {
                    for (int j = 0; j < jobList.size(); j++) {
                        Task job = jobList.get(j);
                        System.out.println("  - [" + nameOr(job.getPriority()) + "] "
                                + job.getTitle() + " [" + nameOr(job.getStatus()) + "] due "
                                + ParseHelper.formatDate(job.getDueDate()));
                    }
                }
            }
        }
        System.out.print("Press Enter to return: ");
        scanner.nextLine();
    }

    private String nameOr(Enum<?> value) {
        return value == null ? "-" : value.name();
    }
}
