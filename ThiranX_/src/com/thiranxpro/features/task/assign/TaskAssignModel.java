package com.thiranxpro.features.task.assign;

import com.thiranxpro.data.dto.Employee;
import com.thiranxpro.data.dto.Notification;
import com.thiranxpro.data.dto.Task;
import com.thiranxpro.data.repository.ThiranXProDB;

import java.util.List;

class TaskAssignModel {
    private final TaskAssignView taskAssignView;

    TaskAssignModel(TaskAssignView taskAssignView) {
        this.taskAssignView = taskAssignView;
    }

    List<Task> getTasksCreatedBy(Long managerId) {
        return ThiranXProDB.getInstance().getTasksCreatedBy(managerId);
    }

    List<Employee> getEligibleEmployees(Long excludeId) {
        return ThiranXProDB.getInstance().getEmployeesExcept(excludeId);
    }

    void assignTask(Task task, Long employeeId) {
        if (task == null || employeeId == null) {
            taskAssignView.onTaskAssignmentFailed("Invalid task or employee");
            return;
        }
        task.setAssignedTo(employeeId);
        if (ThiranXProDB.getInstance().updateTask(task) != null) {
            Employee manager = ThiranXProDB.getInstance().getEmployeeById(task.getAssignedBy());
            String managerName = (manager != null) ? manager.getName() : "A manager";
            String message = managerName + " assigned a task \"" + task.getTitle() + "\" to you.";
            
            ThiranXProDB.getInstance().createTaskNotification(
                    employeeId,
                    task.getId(),
                    message,
                    Notification.NotificationType.TASK_ASSIGNED
            );
            taskAssignView.onTaskAssigned();
        } else {
            taskAssignView.onTaskAssignmentFailed("Failed to update task");
        }
    }
}
