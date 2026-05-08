package com.thiranx.features.task.status;

import com.thiranx.data.dto.Employee;
import com.thiranx.data.dto.Task;
import com.thiranx.util.ConsoleInput;
import com.thiranx.util.ParseHelper;

import java.util.List;
import java.util.Scanner;

public class TaskStatusUpdateView {

    private final TaskStatusUpdateModel taskStatusUpdateModel;
    private final Scanner scanner;
    private final Employee currentUser;

    public TaskStatusUpdateView(Employee currentUser) {
        this.taskStatusUpdateModel = new TaskStatusUpdateModel(this);
        this.scanner = ConsoleInput.getScanner();
        this.currentUser = currentUser;
    }

    public void init() {
        System.out.println();
        System.out.println("Update task status");
        List<Task> jobs = taskStatusUpdateModel.getMyTasks(currentUser);
        if (jobs.isEmpty()) {
            System.out.println("You have no tasks to update.");
            return;
        }

        Task job = pickTask(jobs);
        if (job == null) return;

        System.out.println("Current status: " + nameOr(job.getStatus()));
        Task.TaskStatus nextState = pickStatus();
        if (nextState == null) return;

        String notes = promptRemarks();
        taskStatusUpdateModel.updateStatus(job, nextState, notes, currentUser);
    }

    private Task pickTask(List<Task> jobs) {
        for (; ; ) {
            System.out.println("Select a task:");
            for (int idx = 0; idx < jobs.size(); idx++) {
                Task j = jobs.get(idx);
                System.out.println((idx + 1) + ". " + j.getTitle() + " [" + nameOr(j.getStatus()) + "]");
            }
            System.out.print("Choose an option: ");
            Integer pos = ParseHelper.parseNonNegativeInt(scanner.nextLine());
            if (pos != null && pos >= 1 && pos <= jobs.size()) {
                return jobs.get(pos - 1);
            }
            System.out.println("Select a valid option.");
        }
    }

    private Task.TaskStatus pickStatus() {
        for (; ; ) {
            System.out.println("Select new status:");
            System.out.println("1. OPEN");
            System.out.println("2. IN_PROGRESS");
            System.out.println("3. COMPLETED");
            System.out.println("4. ON_HOLD");
            System.out.println("5. CANCELLED");
            System.out.println("6. REOPENED");
            System.out.print("Choose an option: ");
            Task.TaskStatus state = taskStatusUpdateModel.parseStatus(scanner.nextLine());
            if (state != null) return state;
            System.out.println("Select a valid status.");
        }
    }

    private String promptRemarks() {
        for (; ; ) {
            System.out.print("Enter remarks: ");
            String data = scanner.nextLine();
            String issue = taskStatusUpdateModel.validateRemarks(data);
            if (issue == null) return data.trim();
            System.out.println(issue);
        }
    }

    void onUpdateSuccessful(Task job, Task.TaskStatus prevState) {
        System.out.println("Status updated from " + nameOr(prevState) + " to " + nameOr(job.getStatus()) + ".");
    }

    void onUpdateFailed(String info) {
        System.out.println(info);
    }

    private String nameOr(Enum<?> value) {
        return value == null ? "-" : value.name();
    }
}
