package com.thiranxpro.features.task.detail;

import com.thiranxpro.data.dto.*;
import com.thiranxpro.data.repository.ThiranXProDB;

import java.util.List;

class TaskDetailModel {

    private final TaskDetailView taskDetailView;

    TaskDetailModel(TaskDetailView taskDetailView) {
        this.taskDetailView = taskDetailView;
    }

    Task getTask(Long taskId) {
        return ThiranXProDB.getInstance().getTaskById(taskId);
    }

    Employee getEmployee(Long id) {
        return ThiranXProDB.getInstance().getEmployeeById(id);
    }

    Project getProject(Long id) {
        return ThiranXProDB.getInstance().getProjectById(id);
    }

    List<Comment> getComments(Long taskId) {
        return ThiranXProDB.getInstance().getCommentsForTask(taskId);
    }
void addComment(Comment comment) {
    if (ThiranXProDB.getInstance().addComment(comment) != null) {
        taskDetailView.onCommentAdded();
    }
}

java.util.List<Employee> getEligibleForReassignment(Employee currentEmployee) {
    java.util.List<Employee> eligible = new java.util.ArrayList<>();

    // If manager, add reportees
    if (currentEmployee.getRole() == Employee.Role.MANAGER) {
        eligible.addAll(ThiranXProDB.getInstance().getDirectReports(currentEmployee.getId()));
    }

    // Add teammates (people reporting to the same manager) for everyone
    if (currentEmployee.getReportingTo() != null) {
        List<Employee> teammates = ThiranXProDB.getInstance().getDirectReports(currentEmployee.getReportingTo());
        for (int i = 0; i < teammates.size(); i++) {
            Employee teammate = teammates.get(i);
            if (!teammate.getId().equals(currentEmployee.getId())) {
                boolean exists = false;
                for (int j = 0; j < eligible.size(); j++) {
                    if (eligible.get(j).getId().equals(teammate.getId())) {
                        exists = true;
                        break;
                    }
                }
                if (!exists) eligible.add(teammate);
            }
        }
    }
    return eligible;
}

void reassignTask(Task task, Long newAssigneeId, Employee currentEmployee) {
    task.setAssignedTo(newAssigneeId);
    if (ThiranXProDB.getInstance().updateTask(task) != null) {
        String message = currentEmployee.getName() + " assigned a task \"" + task.getTitle() + "\" to you.";
        ThiranXProDB.getInstance().createTaskNotification(
                newAssigneeId,
                task.getId(),
                message,
                Notification.NotificationType.TASK_ASSIGNED
        );
        taskDetailView.onTaskReassigned();
    }
}
}
