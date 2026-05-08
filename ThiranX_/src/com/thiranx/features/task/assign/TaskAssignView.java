package com.thiranx.features.task.assign;

import com.thiranx.data.dto.Employee;
import com.thiranx.data.dto.Task;
import com.thiranx.util.ConsoleInput;
import com.thiranx.util.ParseHelper;

import java.util.List;
import java.util.Scanner;

public class TaskAssignView {

    private final TaskAssignModel engine;
    private final Scanner reader;
    private final Employee activeStaff;
    private final AssignMode variant;
    private final Task initJob;

    public TaskAssignView(Employee activeStaff, AssignMode variant) {
        this.engine = new TaskAssignModel(this);
        this.reader = ConsoleInput.getScanner();
        this.activeStaff = activeStaff;
        this.variant = variant;
        this.initJob = null;
    }

    public TaskAssignView(Employee activeStaff, Task initJob) {
        this.engine = new TaskAssignModel(this);
        this.reader = ConsoleInput.getScanner();
        this.activeStaff = activeStaff;
        this.variant = AssignMode.MANAGER_ASSIGN;
        this.initJob = initJob;
    }

    public void init() {
        System.out.println();
        Task job = (initJob != null) ? initJob : pickTask();
        if (job == null) return;

        List<Employee> staffList = engine.listAssignees(activeStaff, variant);
        if (staffList.isEmpty()) {
            System.out.println("No employees available to assign.");
            return;
        }

        Employee target = pickTarget(staffList);
        if (target == null) return;

        System.out.print("Confirm assigning task '" + job.getTitle()
                + "' to " + target.getName() + "? (Y/N): ");
        if (!ParseHelper.isYes(reader.nextLine())) {
            System.out.println("Assignment cancelled.");
            return;
        }
        engine.assign(job, target.getId());
    }

    private Task pickTask() {
        List<Task> jobs = engine.listAssignableTasks(variant, activeStaff);
        if (jobs.isEmpty()) {
            if (variant == AssignMode.MANAGER_ASSIGN) {
                System.out.println("No unassigned tasks to assign.");
            } else {
                System.out.println("You have no tasks to reassign.");
            }
            return null;
        }
        String promptHeader = (variant == AssignMode.MANAGER_ASSIGN)
                ? "Select a task to assign:"
                : "Select a task to reassign:";
        for (;;) {
            System.out.println(promptHeader);
            for (int i = 0; i < jobs.size(); i++) {
                Task current = jobs.get(i);
                System.out.println((i + 1) + ". " + current.getTitle()
                        + " [" + (current.getPriority() == null ? "-" : current.getPriority().name())
                        + ", " + (current.getStatus() == null ? "-" : current.getStatus().name()) + "]");
            }
            System.out.print("Choose an option: ");
            Integer selection = ParseHelper.parseNonNegativeInt(reader.nextLine());
            if (selection != null && selection >= 1 && selection <= jobs.size()) {
                return jobs.get(selection - 1);
            }
            System.out.println("Select a valid option.");
        }
    }

    private Employee pickTarget(List<Employee> list) {
        for (;;) {
            System.out.println("Select an employee:");
            for (int i = 0; i < list.size(); i++) {
                Employee member = list.get(i);
                System.out.println((i + 1) + ". " + member.getName() + " (" + member.getEmployeeId()
                        + ", " + (member.getRole() == null ? "-" : member.getRole().name()) + ")");
            }
            System.out.print("Choose an option: ");
            Integer selection = ParseHelper.parseNonNegativeInt(reader.nextLine());
            if (selection != null && selection >= 1 && selection <= list.size()) {
                return list.get(selection - 1);
            }
            System.out.println("Select a valid option.");
        }
    }

    void onAssignSuccessful(Task job) {
        System.out.println("Task assigned successfully.");
    }

    void onAssignFailed(String info) {
        System.out.println(info);
    }
}
