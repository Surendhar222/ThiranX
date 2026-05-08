package com.thiranx.features.task.team;

import com.thiranx.data.dto.Employee;
import com.thiranx.data.dto.Task;
import com.thiranx.data.repository.ThiranXDB;

import java.util.List;

class TeamStatusModel {

    private final TeamStatusView teamStatusView;

    TeamStatusModel(TeamStatusView teamStatusView) {
        this.teamStatusView = teamStatusView;
    }

    List<Employee> getDirectReports(Long bossIdx) {
        return ThiranXDB.getInstance().fetchDirectReports(bossIdx);
    }

    List<Task> getTasksFor(Long staffIdx) {
        return ThiranXDB.getInstance().fetchTaskForEmployee(staffIdx);
    }
}
