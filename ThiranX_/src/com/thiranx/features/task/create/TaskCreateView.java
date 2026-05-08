package com.thiranx.features.task.create;

import com.thiranx.data.dto.Employee;
import com.thiranx.data.dto.Task;
import com.thiranx.features.task.assign.TaskAssignView;
import com.thiranx.util.ConsoleInput;
import com.thiranx.util.ParseHelper;

import java.util.Scanner;

public class TaskCreateView {

    private final TaskCreateModel logic;
    private final Scanner inputScanner;
    private final Employee activeUser;

    public TaskCreateView(Employee currentUser) {
        this.logic = new TaskCreateModel(this);
        this.inputScanner = ConsoleInput.getScanner();
        this.activeUser = currentUser;
    }

    public void init() {
        System.out.println();
        System.out.println("Add a new task");

        String header = readTitle();
        String detail = readDescription();
        Task.Priority rank = readPriority();
        Long deadLine = readDueDate();

        logic.createTask(activeUser, header, detail, rank, deadLine);
    }

    private String readTitle() {
        for (; ; ) {
            System.out.print("Enter task title: ");
            String text = inputScanner.nextLine();
            String issue = logic.checkTitle(text);
            if (issue == null) return text.trim();
            System.out.println(issue);
        }
    }

    private String readDescription() {
        for (; ; ) {
            System.out.print("Enter task description: ");
            String text = inputScanner.nextLine();
            String issue = logic.checkDescription(text);
            if (issue == null) return text.trim();
            System.out.println(issue);
        }
    }

    private Task.Priority readPriority() {
        for (; ; ) {
            System.out.println("Select priority:");
            System.out.println("1. P1");
            System.out.println("2. P2");
            System.out.println("3. P3");
            System.out.print("Choose an option: ");
            Task.Priority rank = logic.mapPriority(inputScanner.nextLine());
            if (rank != null) return rank;
            System.out.println("Select a valid priority.");
        }
    }

    private Long readDueDate() {
        for (; ; ) {
            System.out.print("Enter due date (dd-MM-yyyy): ");
            Long cutOff = logic.mapDeadline(inputScanner.nextLine());
            if (cutOff != null) return cutOff;
            System.out.println("Enter a valid date. Due date must be today or later.");
        }
    }

    void onTaskCreated(Task job) {
        System.out.println();
        System.out.println("Task created successfully.");
        System.out.println("Task id: " + job.getId());
        System.out.print("Do you want to assign this task now? (Y/N): ");
        if (ParseHelper.isYes(inputScanner.nextLine())) {
            new TaskAssignView(activeUser, job).init();
        } else {
            System.out.println("Task saved without an assignee. Use Assign a task later.");
        }
    }

    void onTaskCreateFailed(String note) {
        System.out.println(note);
    }
}
