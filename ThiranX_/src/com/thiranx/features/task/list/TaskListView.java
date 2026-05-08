package com.thiranx.features.task.list;

import com.thiranx.data.dto.Employee;
import com.thiranx.data.dto.Task;
import com.thiranx.util.ConsoleInput;
import com.thiranx.util.ParseHelper;

import java.util.List;
import java.util.Scanner;

public class TaskListView {

    private final TaskListModel taskListModel;
    private final Scanner scanner;
    private final Employee currentUser;

    public TaskListView(Employee currentUser) {
        this.taskListModel = new TaskListModel(this);
        this.scanner = ConsoleInput.getScanner();
        this.currentUser = currentUser;
    }

    public void init() {
        System.out.println();
        System.out.println("My Tasks");
        Long staffId = (currentUser == null) ? null : currentUser.getId();
        List<Task> jobList = taskListModel.getMyTasks(staffId);
        if (jobList.isEmpty()) {
            System.out.println("You have no tasks assigned.");
        } else {
            System.out.println("#   Id   Title                          Priority  Status         Due Date     Assigned By");
            for (int idx = 0; idx < jobList.size(); idx++) {
                Task j = jobList.get(idx);
                String line = String.format(
                        "%-3d %-4s %-30s %-9s %-14s %-12s %s",
                        (idx + 1),
                        j.getId() == null ? "-" : String.valueOf(j.getId()),
                        truncate(safe(j.getTitle()), 30),
                        nameOr(j.getPriority()),
                        nameOr(j.getStatus()),
                        ParseHelper.formatDate(j.getDueDate()),
                        taskListModel.getEmployeeName(j.getAssignedBy()));
                System.out.println(line);
            }
        }
        System.out.print("Press Enter to return: ");
        scanner.nextLine();
    }

    private String safe(String txt) {
        return txt == null ? "-" : txt;
    }

    private String truncate(String txt, int limit) {
        if (txt.length() <= limit) return txt;
        return txt.substring(0, limit - 1) + "~";
    }

    private String nameOr(Enum<?> value) {
        return value == null ? "-" : value.name();
    }
}
