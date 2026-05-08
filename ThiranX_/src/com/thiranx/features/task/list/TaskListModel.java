package com.thiranx.features.task.list;

import com.thiranx.data.dto.Task;
import com.thiranx.data.repository.ThiranXDB;

import java.util.List;

class TaskListModel {

    private final TaskListView taskListView;

    TaskListModel(TaskListView taskListView) {
        this.taskListView = taskListView;
    }

    List<Task> getMyTasks(Long staffIdx) {
        return ThiranXDB.getInstance().fetchTaskForEmployee(staffIdx);
    }

    String getEmployeeName(Long pos) {
        if (pos == null) return "-";
        com.thiranx.data.dto.Employee staff = ThiranXDB.getInstance().findEmployeeById(pos);
        return (staff == null || staff.getName() == null) ? "-" : staff.getName();
    }
}
