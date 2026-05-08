package com.thiranx.features.task.status;

import com.thiranx.data.dto.Employee;
import com.thiranx.data.dto.Notification;
import com.thiranx.data.dto.Task;
import com.thiranx.data.dto.TaskStatusHistory;
import com.thiranx.data.repository.ThiranXDB;

import java.util.List;

class TaskStatusUpdateModel {

    private static final int MAX_REMARKS = 500;

    private final TaskStatusUpdateView taskStatusUpdateView;

    TaskStatusUpdateModel(TaskStatusUpdateView taskStatusUpdateView) {
        this.taskStatusUpdateView = taskStatusUpdateView;
    }

    List<Task> getMyTasks(Employee staff) {
        Long idx = (staff == null) ? null : staff.getId();
        return ThiranXDB.getInstance().fetchTaskForEmployee(idx);
    }

    Task.TaskStatus parseStatus(String pick) {
        if (pick == null) return null;
        String p = pick.trim();
        if (p.equals("1") || p.equalsIgnoreCase("OPEN")) return Task.TaskStatus.OPEN;
        if (p.equals("2") || p.equalsIgnoreCase("IN_PROGRESS")) return Task.TaskStatus.IN_PROGRESS;
        if (p.equals("3") || p.equalsIgnoreCase("COMPLETED")) return Task.TaskStatus.COMPLETED;
        if (p.equals("4") || p.equalsIgnoreCase("ON_HOLD")) return Task.TaskStatus.ON_HOLD;
        if (p.equals("5") || p.equalsIgnoreCase("CANCELLED")) return Task.TaskStatus.CANCELLED;
        if (p.equals("6") || p.equalsIgnoreCase("REOPENED")) return Task.TaskStatus.REOPENED;
        return null;
    }

    String validateRemarks(String notes) {
        if (notes == null || notes.trim().isEmpty()) return "Remarks cannot be empty";
        if (notes.trim().length() > MAX_REMARKS) {
            return "Remarks cannot exceed " + MAX_REMARKS + " characters";
        }
        return null;
    }

    void updateStatus(Task job, Task.TaskStatus nextState, String notes, Employee staff) {
        if (job == null || nextState == null || staff == null) {
            taskStatusUpdateView.onUpdateFailed("Could not update status. Please try again.");
            return;
        }
        if (nextState == job.getStatus()) {
            taskStatusUpdateView.onUpdateFailed("New status must differ from current status.");
            return;
        }

        Task.TaskStatus prevState = job.getStatus();

        TaskStatusHistory log = new TaskStatusHistory();
        log.setTaskId(job.getId());
        log.setChangedBy(staff.getId());
        log.setOldStatus(prevState);
        log.setNewStatus(nextState);
        log.setRemarks(notes == null ? "" : notes.trim());
        ThiranXDB.getInstance().recordStatusChange(log);

        job.setStatus(nextState);
        if (nextState == Task.TaskStatus.COMPLETED) {
            job.setCompletedTime(System.currentTimeMillis());
        } else if (nextState == Task.TaskStatus.REOPENED) {
            job.setCompletedTime(null);
        }
        Task done = ThiranXDB.getInstance().updateTask(job);
        if (done == null) {
            taskStatusUpdateView.onUpdateFailed("Could not update status. Please try again.");
            return;
        }
        notifyCreator(done, prevState, nextState, staff);
        taskStatusUpdateView.onUpdateSuccessful(done, prevState);
    }

    private void notifyCreator(Task job, Task.TaskStatus prevState,
                               Task.TaskStatus nextState, Employee staff) {
        Long bossIdx = job.getAssignedBy();
        if (bossIdx == null) return;
        if (staff != null && bossIdx.equals(staff.getId())) return;

        Notification alert = new Notification();
        alert.setEmployeeId(bossIdx);
        alert.setTaskId(job.getId());
        alert.setType(Notification.NotificationType.STATUS_UPDATED);
        String person = (staff == null || staff.getName() == null) ? "an employee" : staff.getName();
        alert.setMessage("Task '" + job.getTitle() + "' status changed from "
                + prevState + " to " + nextState + " by " + person);
        ThiranXDB.getInstance().pushAlert(alert);
    }
}
