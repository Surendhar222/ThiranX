package com.thiranx.features.task.create;

import com.thiranx.data.dto.Employee;
import com.thiranx.data.dto.Task;
import com.thiranx.data.repository.ThiranXDB;
import com.thiranx.util.ParseHelper;

class TaskCreateModel {

    private static final int MIN_LENGTH = 3;
    private static final int MAX_LENGTH = 100;
    private static final int LIMIT_DESC = 500;

    private final TaskCreateView screen;

    TaskCreateModel(TaskCreateView screen) {
        this.screen = screen;
    }

    String checkTitle(String text) {
        if (text == null || text.trim().isEmpty()) return "Title cannot be empty";
        String cleaned = text.trim();
        if (cleaned.length() < MIN_LENGTH || cleaned.length() > MAX_LENGTH) {
            return "Title must be between " + MIN_LENGTH + " and " + MAX_LENGTH + " characters";
        }
        return null;
    }

    String checkDescription(String info) {
        if (info == null || info.trim().isEmpty()) return "Description cannot be empty";
        if (info.trim().length() > LIMIT_DESC) {
            return "Description cannot exceed " + LIMIT_DESC + " characters";
        }
        return null;
    }

    Task.Priority mapPriority(String input) {
        if (input == null) return null;
        String val = input.trim();
        if (val.equals("1") || val.equalsIgnoreCase("P1")) return Task.Priority.P1;
        if (val.equals("2") || val.equalsIgnoreCase("P2")) return Task.Priority.P2;
        if (val.equals("3") || val.equalsIgnoreCase("P3")) return Task.Priority.P3;
        return null;
    }

    Long mapDeadline(String dateStr) {
        Long deadline = ParseHelper.parseDate(dateStr);
        if (deadline == null) return null;
        if (!ParseHelper.isTodayOrFuture(deadline)) return null;
        return deadline;
    }

    void createTask(Employee currentEmployee, String heading, String details,
                    Task.Priority priority, Long dueDate) {
        Task job = new Task();
        job.setTitle(heading.trim());
        job.setDescription(details.trim());
        job.setPriority(priority);
        job.setDueDate(dueDate);
        job.setAssignedBy(currentEmployee == null ? null : currentEmployee.getId());
        job.setAssignedTo(null);
        job.setStatus(Task.TaskStatus.OPEN);

        Task stored = ThiranXDB.getInstance().addTask(job);
        if (stored == null) {
            screen.onTaskCreateFailed("Could not create task. Please try again.");
            return;
        }
        screen.onTaskCreated(stored);
    }
}
