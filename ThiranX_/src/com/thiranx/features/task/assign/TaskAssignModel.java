package com.thiranx.features.task.assign;

import com.thiranx.data.dto.Employee;
import com.thiranx.data.dto.Notification;
import com.thiranx.data.dto.Task;
import com.thiranx.data.repository.ThiranXDB;

import java.util.ArrayList;
import java.util.List;

class TaskAssignModel {

    private final TaskAssignView screen;

    TaskAssignModel(TaskAssignView screen) {
        this.screen = screen;
    }

    List<Task> listAssignableTasks(AssignMode variant, Employee activeStaff) {
        if (variant == null || activeStaff == null) return new ArrayList<>();
        if (variant == AssignMode.MANAGER_ASSIGN) {
            return ThiranXDB.getInstance().fetchUnassignedTasksBy(activeStaff.getId());
        }
        return ThiranXDB.getInstance().fetchTaskForEmployee(activeStaff.getId());
    }

    List<Employee> listAssignees(Employee activeStaff, AssignMode variant) {
        if (variant == AssignMode.MANAGER_ASSIGN) {
            return ThiranXDB.getInstance().fetchEmployeesExcept(null);
        }
        Long skipId = activeStaff == null ? null : activeStaff.getId();
        List<Employee> total = ThiranXDB.getInstance().fetchEmployeesExcept(skipId);
        if (variant == AssignMode.EMPLOYEE_REASSIGN) {
            List<Employee> candidates = new ArrayList<>();
            for (int i = 0; i < total.size(); i++) {
                Employee person = total.get(i);
                if (person.getRole() == Employee.Role.EMPLOYEE) {
                    candidates.add(person);
                }
            }
            return candidates;
        }
        return total;
    }

    void assign(Task job, Long targetStaffId) {
        if (job == null || targetStaffId == null) {
            screen.onAssignFailed("Could not update task. Please try again.");
            return;
        }
        job.setAssignedTo(targetStaffId);
        Task result = ThiranXDB.getInstance().updateTask(job);
        if (result == null) {
            screen.onAssignFailed("Could not update task. Please try again.");
            return;
        }
        Notification alert = new Notification();
        alert.setEmployeeId(targetStaffId);
        alert.setTaskId(result.getId());
        alert.setType(Notification.NotificationType.TASK_ASSIGNED);
        alert.setMessage("You have been assigned task: " + result.getTitle());
        ThiranXDB.getInstance().pushAlert(alert);

        screen.onAssignSuccessful(result);
    }
}
