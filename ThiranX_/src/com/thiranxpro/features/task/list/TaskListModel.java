package com.thiranxpro.features.task.list;

import com.thiranxpro.data.dto.Task;
import com.thiranxpro.data.repository.ThiranXProDB;

import java.util.List;

class TaskListModel {

    private final TaskListView taskListView;

    TaskListModel(TaskListView taskListView) {
        this.taskListView = taskListView;
    }

    List<Task> getTasksAssignedTo(Long employeeId) {
        return ThiranXProDB.getInstance().getTasksAssignedTo(employeeId);
    }

    List<Task> getTasksCreatedBy(Long managerId) {
        return ThiranXProDB.getInstance().getTasksCreatedBy(managerId);
    }
}
