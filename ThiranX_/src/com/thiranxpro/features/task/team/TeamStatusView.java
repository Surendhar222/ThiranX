package com.thiranxpro.features.task.team;

import com.thiranxpro.data.dto.Employee;
import com.thiranxpro.data.dto.Task;
import com.thiranxpro.data.repository.ThiranXProDB;

import java.util.List;

public class TeamStatusView {

    private final Employee manager;

    public TeamStatusView(Employee manager) {
        this.manager = manager;
    }

    public void init() {
        System.out.println("\n--- Team Status ---");
        List<Employee> reports = ThiranXProDB.getInstance().getDirectReports(manager.getId());
        if (reports.isEmpty()) {
            System.out.println("No direct reports.");
        } else {
            for (Employee e : reports) {
                List<Task> tasks = ThiranXProDB.getInstance().getTasksAssignedTo(e.getId());
                long completed = tasks.stream().filter(t -> t.getStatus() == Task.TaskStatus.COMPLETED).count();
                System.out.println("Employee: " + e.getName() + " | Tasks: " + tasks.size() + " | Completed: " + completed);
            }
        }
        System.out.println("--------------------");
    }
}
