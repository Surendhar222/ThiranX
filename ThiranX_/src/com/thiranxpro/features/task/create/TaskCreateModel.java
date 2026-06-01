package com.thiranxpro.features.task.create;

import com.thiranxpro.data.dto.Employee;
import com.thiranxpro.data.dto.Notification;
import com.thiranxpro.data.dto.Project;
import com.thiranxpro.data.dto.Task;
import com.thiranxpro.data.repository.ThiranXProDB;

import java.util.List;

class TaskCreateModel {

    private final TaskCreateView taskCreateView;

    TaskCreateModel(TaskCreateView taskCreateView) {
        this.taskCreateView = taskCreateView;
    }

    java.util.List<Project> getProjects(Long managerId) {
        return ThiranXProDB.getInstance().getProjectsByManager(managerId);
    }

    java.util.List<Employee> getActiveEmployees(Long excludeId) {
        return ThiranXProDB.getInstance().getEmployeesExcept(excludeId);
    }

    void createTask(Task task) {
        if (task.getTitle() == null || task.getTitle().isEmpty()) {
            taskCreateView.onTaskCreationFailed("Title is required");
            return;
        }
        Task created = ThiranXProDB.getInstance().addTask(task);
        if (created != null) {
            if (created.getAssignedTo() != null) {
                Employee manager = ThiranXProDB.getInstance().getEmployeeById(created.getAssignedBy());
                String managerName = (manager != null) ? manager.getName() : "A manager";
                String message = managerName + " assigned a task \"" + created.getTitle() + "\" to you.";
                ThiranXProDB.getInstance().createTaskNotification(
                        created.getAssignedTo(),
                        created.getId(),
                        message,
                        Notification.NotificationType.TASK_ASSIGNED
                );
            }
            taskCreateView.onTaskCreated(created);
        } else {
            taskCreateView.onTaskCreationFailed("Internal error");
        }
    }
}
