package com.thiranxpro.data.repository;

import com.thiranxpro.data.dto.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ThiranXProDB {

    private ThiranXProDB() {
    }

    private static ThiranXProDB instance = null;

    public static ThiranXProDB getInstance() {
        if (instance == null) {
            instance = new ThiranXProDB();
        }
        return instance;
    }

    private final List<Employee> employees = new ArrayList<>();
    private final List<Task> tasks = new ArrayList<>();
    private final List<TaskStatusHistory> taskStatusHistories = new ArrayList<>();
    private final List<Notification> notifications = new ArrayList<>();
    private final List<Project> projects = new ArrayList<>();
    private final List<Comment> comments = new ArrayList<>();

    private long employeePk = 0L;
    private long taskPk = 0L;
    private long taskStatusHistoryPk = 0L;
    private long notificationPk = 0L;
    private long projectPk = 0L;
    private long commentPk = 0L;

    public Employee addEmployee(Employee employee) {
        if (employee == null) return null;
        if (employee.getEmail() == null || employee.getEmail().trim().isEmpty()) return null;

        employeePk++;
        employee.setId(employeePk);
        employee.setEmployeeId(String.format(Locale.ROOT, "EMP%05d", employeePk));
        if (employee.getCreatedAt() == null) {
            employee.setCreatedAt(System.currentTimeMillis());
        }
        if (employee.getStatus() == null) {
            employee.setStatus(Employee.EmployeeStatus.ACTIVE);
        }
        if (employee.getRole() == null) {
            employee.setRole(Employee.Role.EMPLOYEE);
        }
        employees.add(employee);
        return employee;
    }

    public Employee getEmployeeByEmail(String email) {
        if (email == null) return null;
        String key = email.trim().toLowerCase(Locale.ROOT);
        if (key.isEmpty()) return null;
        for (Employee current : employees) {
            if (current.getEmail() != null
                    && current.getEmail().trim().toLowerCase(Locale.ROOT).equals(key)) {
                return current;
            }
        }
        return null;
    }

    public Employee authenticateEmployee(String email, String password) {
        Employee employee = getEmployeeByEmail(email);
        if (employee == null) return null;
        if (password == null || !password.equals(employee.getPassword())) return null;
        return employee;
    }

    public Employee getEmployeeById(Long id) {
        if (id == null) return null;
        for (Employee current : employees) {
            if (id.equals(current.getId())) return current;
        }
        return null;
    }

    public List<Employee> getEmployees() {
        return new ArrayList<>(employees);
    }

    public List<Employee> getEmployeesExcept(Long excludeId) {
        List<Employee> result = new ArrayList<>();
        for (Employee current : employees) {
            if (current.getStatus() != Employee.EmployeeStatus.ACTIVE) continue;
            if (excludeId != null && excludeId.equals(current.getId())) continue;
            result.add(current);
        }
        return result;
    }

    public List<Employee> getActiveManagers() {
        List<Employee> result = new ArrayList<>();
        for (Employee current : employees) {
            if (current.getRole() == Employee.Role.MANAGER
                    && current.getStatus() == Employee.EmployeeStatus.ACTIVE) {
                result.add(current);
            }
        }
        return result;
    }

    public Task addTask(Task task) {
        if (task == null) return null;
        taskPk++;
        task.setId(taskPk);
        long now = System.currentTimeMillis();
        if (task.getCreatedTime() == null) task.setCreatedTime(now);
        task.setUpdatedTime(now);
        if (task.getStatus() == null) task.setStatus(Task.TaskStatus.OPEN);
        tasks.add(task);
        return task;
    }

    public Task updateTask(Task task) {
        if (task == null || task.getId() == null) return null;
        for (int i = 0; i < tasks.size(); i++) {
            if (task.getId().equals(tasks.get(i).getId())) {
                task.setUpdatedTime(System.currentTimeMillis());
                tasks.set(i, task);
                return task;
            }
        }
        return null;
    }

    public Task getTaskById(Long id) {
        if (id == null) return null;
        for (Task task : tasks) {
            if (id.equals(task.getId())) return task;
        }
        return null;
    }

    public List<Task> getTasksAssignedTo(Long employeeId) {
        List<Task> result = new ArrayList<>();
        if (employeeId == null) return result;
        for (Task current : tasks) {
            if (employeeId.equals(current.getAssignedTo())) result.add(current);
        }
        return result;
    }

    public List<Task> getTasksCreatedBy(Long assignedById) {
        List<Task> result = new ArrayList<>();
        if (assignedById == null) return result;
        for (Task current : tasks) {
            if (assignedById.equals(current.getAssignedBy())) result.add(current);
        }
        return result;
    }

    public List<Task> getUnassignedTasksCreatedBy(Long managerId) {
        List<Task> result = new ArrayList<>();
        if (managerId == null) return result;
        for (Task current : tasks) {
            if (current.getAssignedTo() == null
                    && managerId.equals(current.getAssignedBy())) {
                result.add(current);
            }
        }
        return result;
    }

    public List<Employee> getDirectReports(Long managerId) {
        List<Employee> result = new ArrayList<>();
        if (managerId == null) return result;
        for (Employee current : employees) {
            if (managerId.equals(current.getReportingTo())) result.add(current);
        }
        return result;
    }

    public TaskStatusHistory addStatusHistory(TaskStatusHistory history) {
        if (history == null || history.getTaskId() == null) return null;
        taskStatusHistoryPk++;
        history.setId(taskStatusHistoryPk);
        if (history.getChangedTime() == null) {
            history.setChangedTime(System.currentTimeMillis());
        }
        taskStatusHistories.add(history);
        return history;
    }

    public List<TaskStatusHistory> getStatusHistoryForTask(Long taskId) {
        List<TaskStatusHistory> result = new ArrayList<>();
        if (taskId == null) return result;
        for (TaskStatusHistory current : taskStatusHistories) {
            if (taskId.equals(current.getTaskId())) result.add(current);
        }
        return result;
    }

    public Notification addNotification(Notification notification) {
        if (notification == null || notification.getEmployeeId() == null) return null;
        notificationPk++;
        notification.setId(notificationPk);
        if (notification.getCreatedTime() == null) {
            notification.setCreatedTime(System.currentTimeMillis());
        }
        if (notification.getIsRead() == null) {
            notification.setIsRead(Boolean.FALSE);
        }
        notifications.add(notification);
        return notification;
    }

    public void createTaskNotification(Long employeeId, Long taskId, String message, Notification.NotificationType type) {
        Notification notification = new Notification();
        notification.setEmployeeId(employeeId);
        notification.setTaskId(taskId);
        notification.setMessage(message);
        notification.setType(type);
        addNotification(notification);
    }

    public List<Notification> getNotificationsFor(Long employeeId) {
        List<Notification> result = new ArrayList<>();
        if (employeeId == null) return result;
        for (Notification current : notifications) {
            if (employeeId.equals(current.getEmployeeId())) result.add(current);
        }
        return result;
    }

    public int markNotificationsRead(Long employeeId) {
        if (employeeId == null) return 0;
        int count = 0;
        for (Notification current : notifications) {
            if (employeeId.equals(current.getEmployeeId())
                    && !Boolean.TRUE.equals(current.getIsRead())) {
                current.setIsRead(Boolean.TRUE);
                count++;
            }
        }
        return count;
    }

    // New Project methods
    public Project addProject(Project project) {
        if (project == null) return null;
        projectPk++;
        project.setId(projectPk);
        if (project.getCreatedAt() == null) {
            project.setCreatedAt(System.currentTimeMillis());
        }
        projects.add(project);
        return project;
    }

    public List<Project> getProjectsByManager(Long managerId) {
        List<Project> result = new ArrayList<>();
        if (managerId == null) return result;
        for (Project p : projects) {
            if (managerId.equals(p.getManagerId())) result.add(p);
        }
        return result;
    }

    public Project getProjectById(Long id) {
        if (id == null) return null;
        for (Project p : projects) {
            if (id.equals(p.getId())) return p;
        }
        return null;
    }

    public List<Task> getTasksForProject(Long projectId) {
        List<Task> result = new ArrayList<>();
        if (projectId == null) return result;
        for (Task t : tasks) {
            if (projectId.equals(t.getProjectId())) result.add(t);
        }
        return result;
    }

    // New Comment methods
    public Comment addComment(Comment comment) {
        if (comment == null) return null;
        commentPk++;
        comment.setId(commentPk);
        if (comment.getCreatedAt() == null) {
            comment.setCreatedAt(System.currentTimeMillis());
        }
        comments.add(comment);
        return comment;
    }

    public List<Comment> getCommentsForTask(Long taskId) {
        List<Comment> result = new ArrayList<>();
        if (taskId == null) return result;
        for (Comment c : comments) {
            if (taskId.equals(c.getTaskId())) result.add(c);
        }
        return result;
    }
}
