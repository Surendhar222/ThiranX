package com.thiranx.features.task.detail;

import com.thiranx.data.dto.Employee;
import com.thiranx.data.dto.Task;
import com.thiranx.data.dto.TaskStatusHistory;
import com.thiranx.util.ConsoleInput;
import com.thiranx.util.ParseHelper;

import java.util.List;
import java.util.Scanner;

public class TaskDetailView {

    private final TaskDetailModel taskDetailModel;
    private final Scanner scanner;
    private final Employee currentUser;

    public TaskDetailView(Employee currentUser) {
        this.taskDetailModel = new TaskDetailModel(this);
        this.scanner = ConsoleInput.getScanner();
        this.currentUser = currentUser;
    }

    public void init() {
        System.out.println();
        System.out.println("Task details");
        List<Task> jobs = taskDetailModel.getVisibleTasks(currentUser);
        if (jobs.isEmpty()) {
            System.out.println("You have no tasks to view.");
            return;
        }

        Task job = pickTask(jobs);
        if (job == null) return;

        printTask(job);
        printHistory(job);

        System.out.print("Press Enter to return: ");
        scanner.nextLine();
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

    private void printTask(Task job) {
        System.out.println();
        System.out.println("Id           : " + job.getId());
        System.out.println("Title        : " + job.getTitle());
        System.out.println("Description  : " + job.getDescription());
        System.out.println("Priority     : " + nameOr(job.getPriority()));
        System.out.println("Status       : " + nameOr(job.getStatus()));
        System.out.println("Assigned by  : " + taskDetailModel.getEmployeeName(job.getAssignedBy()));
        System.out.println("Assigned to  : " + taskDetailModel.getEmployeeName(job.getAssignedTo()));
        System.out.println("Due date     : " + ParseHelper.formatDate(job.getDueDate()));
        System.out.println("Created at   : " + ParseHelper.formatDateTime(job.getCreatedTime()));
        System.out.println("Updated at   : " + ParseHelper.formatDateTime(job.getUpdatedTime()));
        System.out.println("Completed at : " + ParseHelper.formatDateTime(job.getCompletedTime()));
    }

    private void printHistory(Task job) {
        System.out.println();
        System.out.println("Status history");
        List<TaskStatusHistory> records = taskDetailModel.getHistoryFor(job.getId());
        if (records.isEmpty()) {
            System.out.println("No status history yet.");
            return;
        }
        for (int k = 0; k < records.size(); k++) {
            TaskStatusHistory item = records.get(k);
            System.out.println(ParseHelper.formatDateTime(item.getChangedTime())
                    + " | " + taskDetailModel.getEmployeeName(item.getChangedBy())
                    + " | " + nameOr(item.getOldStatus()) + " -> " + nameOr(item.getNewStatus())
                    + " | " + (item.getRemarks() == null ? "" : item.getRemarks()));
        }
    }

    private String nameOr(Enum<?> value) {
        return value == null ? "-" : value.name();
    }
}
