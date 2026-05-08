package com.thiranx.features.task.detail;

import com.thiranx.data.dto.Employee;
import com.thiranx.data.dto.Task;
import com.thiranx.data.dto.TaskStatusHistory;
import com.thiranx.data.repository.ThiranXDB;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

class TaskDetailModel {

    private final TaskDetailView taskDetailView;

    TaskDetailModel(TaskDetailView taskDetailView) {
        this.taskDetailView = taskDetailView;
    }

    List<Task> getVisibleTasks(Employee staff) {
        List<Task> outcome = new ArrayList<>();
        if (staff == null || staff.getId() == null) return outcome;
        Long staffId = staff.getId();
        Set<Long> tracked = new HashSet<>();

        List<Task> assignedJobs = ThiranXDB.getInstance().fetchTaskForEmployee(staffId);
        for (int i = 0; i < assignedJobs.size(); i++) {
            Task job = assignedJobs.get(i);
            if (job.getId() != null && tracked.add(job.getId())) outcome.add(job);
        }
        List<Task> createdJobs = ThiranXDB.getInstance().fetchTasksCreatedBy(staffId);
        for (int j = 0; j < createdJobs.size(); j++) {
            Task job = createdJobs.get(j);
            if (job.getId() != null && tracked.add(job.getId())) outcome.add(job);
        }
        return outcome;
    }

    List<TaskStatusHistory> getHistoryFor(Long jobId) {
        return ThiranXDB.getInstance().fetchHistoryForTask(jobId);
    }

    String getEmployeeName(Long idx) {
        if (idx == null) return "-";
        Employee worker = ThiranXDB.getInstance().findEmployeeById(idx);
        return (worker == null || worker.getName() == null) ? "-" : worker.getName();
    }
}
