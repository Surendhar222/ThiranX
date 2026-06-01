package com.thiranxpro.features.task.status;

import com.thiranxpro.data.dto.Task;
import com.thiranxpro.data.dto.TaskStatusHistory;
import com.thiranxpro.data.repository.ThiranXProDB;

class TaskStatusUpdateModel {

    private final TaskStatusUpdateView view;

    TaskStatusUpdateModel(TaskStatusUpdateView view) {
        this.view = view;
    }

    void updateStatus(Task task, Task.TaskStatus newStatus, String remarks, Long employeeId) {
        Task.TaskStatus oldStatus = task.getStatus();
        task.setStatus(newStatus);
        task.setRemarks(remarks);
        ThiranXProDB.getInstance().updateTask(task);

        TaskStatusHistory history = new TaskStatusHistory();
        history.setTaskId(task.getId());
        history.setChangedBy(employeeId);
        history.setOldStatus(oldStatus);
        history.setNewStatus(newStatus);
        history.setRemarks(remarks);
        ThiranXProDB.getInstance().addStatusHistory(history);

        view.onStatusUpdated();
    }
}
