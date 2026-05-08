package com.thiranx.data.repository;

import com.thiranx.data.dto.Employee;
import com.thiranx.data.dto.Notification;
import com.thiranx.data.dto.Task;
import com.thiranx.data.dto.TaskStatusHistory;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ThiranXDB {

    private ThiranXDB() {
    }

    private static ThiranXDB instance = null;

    public static final ThiranXDB getInstance() {
        if (instance == null) {
            instance = new ThiranXDB();
        }
        return instance;
    }

    private final List<Employee> employeeList = new ArrayList<>();
    private final List<Task> taskList = new ArrayList<>();
    private final List<TaskStatusHistory> taskStatusHistoryList = new ArrayList<>();
    private final List<Notification> notificationList = new ArrayList<>();
    private long employeeCounter = 0L;
    private long taskCounter = 0L;
    private long taskStatusHistoryCounter = 0L;
    private long notificationCounter = 0L;

    public Employee insertEmployee(Employee emp) {
        if (emp == null) return null;
        if (emp.getEmail() == null || emp.getEmail().trim().isEmpty()) return null;

        employeeCounter++;
        emp.setId(employeeCounter);
        emp.setEmployeeId(String.format(Locale.ROOT, "EMP%05d", employeeCounter));
        if (emp.getCreatedAt() == null) {
            emp.setCreatedAt(System.currentTimeMillis());
        }
        if (emp.getStatus() == null) {
            emp.setStatus(Employee.EmployeeStatus.ACTIVE);
        }
        if (emp.getRole() == null) {
            emp.setRole(Employee.Role.EMPLOYEE);
        }
        employeeList.add(emp);
        return emp;
    }

    public Employee findEmployeeByEmail(String email) {
        if (email == null) return null;
        String searchMail = email.trim().toLowerCase(Locale.ROOT);

        if (searchMail.isEmpty()) return null;

        for (int i = 0; i < employeeList.size(); i++) {
            Employee current = employeeList.get(i);
            if (current.getEmail() != null
                    && current.getEmail().trim().toLowerCase(Locale.ROOT).equals(searchMail)) {
                return current;
            }
        }
        return null;
    }

    public Employee verifyEmployee(String email, String pass) {
        Employee emp = findEmployeeByEmail(email);
        if (emp == null) return null;
        if (pass == null || !pass.equals(emp.getPassword())) return null;
        return emp;
    }

    public Employee findEmployeeById(Long id) {
        if (id == null) return null;
        for (int i = 0; i < employeeList.size(); i++) {
            Employee current = employeeList.get(i);
            if (id.equals(current.getId())) return current;
        }
        return null;
    }

    public List<Employee> fetchAllEmployees() {
        return new ArrayList<>(employeeList);
    }

    public List<Employee> fetchEmployeesExcept(Long skipId) {

        List<Employee> results = new ArrayList<>();
        for (int i = 0; i < employeeList.size(); i++) {
            Employee current = employeeList.get(i);
            if (current.getStatus() != Employee.EmployeeStatus.ACTIVE) continue;
            if (skipId != null && skipId.equals(current.getId())) continue;
            results.add(current);
        }

        return results;
    }

    public List<Employee> fetchActiveManagers() {
        List<Employee> results = new ArrayList<>();
        for (int i = 0; i < employeeList.size(); i++) {
            Employee current = employeeList.get(i);
            if (current.getRole() == Employee.Role.MANAGER
                    && current.getStatus() == Employee.EmployeeStatus.ACTIVE) {
                results.add(current);
            }
        }
        return results;
    }

    public Task addTask(Task job) {
        if (job == null) return null;
        taskCounter++;
        job.setId(taskCounter);
        long timestamp = System.currentTimeMillis();
        if (job.getCreatedTime() == null) job.setCreatedTime(timestamp);
        job.setUpdatedTime(timestamp);
        if (job.getStatus() == null) job.setStatus(Task.TaskStatus.OPEN);
        taskList.add(job);
        return job;
    }

    public Task updateTask(Task job) {
        if (job == null || job.getId() == null) return null;
        for (int j = 0; j < taskList.size(); j++) {
            if (job.getId().equals(taskList.get(j).getId())) {
                job.setUpdatedTime(System.currentTimeMillis());
                taskList.set(j, job);
                return job;
            }
        }
        return null;
    }

    public List<Task> fetchTaskForEmployee(Long staffId) {
        List<Task> results = new ArrayList<>();
        if (staffId == null) return results;
        for (int i = 0; i < taskList.size(); i++) {
            Task current = taskList.get(i);
            if (staffId.equals(current.getAssignedTo())) results.add(current);
        }
        return results;
    }

    public List<Task> fetchTasksCreatedBy(Long creatorId) {
        List<Task> results = new ArrayList<>();
        if (creatorId == null) return results;
        for (int i = 0; i < taskList.size(); i++) {
            Task current = taskList.get(i);
            if (creatorId.equals(current.getAssignedBy())) results.add(current);
        }
        return results;
    }

    public List<Task> fetchUnassignedTasksBy(Long managerId) {
        List<Task> results = new ArrayList<>();
        if (managerId == null) return results;
        for (int i = 0; i < taskList.size(); i++) {
            Task current = taskList.get(i);
            if (current.getAssignedTo() == null
                    && managerId.equals(current.getAssignedBy())) {
                results.add(current);
            }
        }
        return results;
    }

    public List<Employee> fetchDirectReports(Long managerId) {
        List<Employee> results = new ArrayList<>();
        if (managerId == null) return results;
        for (int i = 0; i < employeeList.size(); i++) {
            Employee current = employeeList.get(i);
            if (managerId.equals(current.getReportingTo())) results.add(current);
        }
        return results;
    }

    public TaskStatusHistory recordStatusChange(TaskStatusHistory log) {
        if (log == null || log.getTaskId() == null) return null;
        taskStatusHistoryCounter++;
        log.setId(taskStatusHistoryCounter);
        if (log.getChangedTime() == null) {
            log.setChangedTime(System.currentTimeMillis());
        }
        taskStatusHistoryList.add(log);
        return log;
    }

    public List<TaskStatusHistory> fetchHistoryForTask(Long jobId) {
        List<TaskStatusHistory> results = new ArrayList<>();
        if (jobId == null) return results;
        for (int i = 0; i < taskStatusHistoryList.size(); i++) {
            TaskStatusHistory current = taskStatusHistoryList.get(i);
            if (jobId.equals(current.getTaskId())) results.add(current);
        }
        return results;
    }

    public Notification pushAlert(Notification alert) {
        if (alert == null || alert.getEmployeeId() == null) return null;
        notificationCounter++;
        alert.setId(notificationCounter);
        if (alert.getCreatedTime() == null) {
            alert.setCreatedTime(System.currentTimeMillis());
        }
        if (alert.getIsRead() == null) {
            alert.setIsRead(Boolean.FALSE);
        }
        notificationList.add(alert);
        return alert;
    }

    public List<Notification> fetchAlertsFor(Long staffId) {
        List<Notification> results = new ArrayList<>();
        if (staffId == null) return results;
        for (int i = 0; i < notificationList.size(); i++) {
            Notification current = notificationList.get(i);
            if (staffId.equals(current.getEmployeeId())) results.add(current);
        }
        return results;
    }

    public int updateAlertsAsRead(Long staffId) {
        if (staffId == null) return 0;
        int total = 0;
        for (int i = 0; i < notificationList.size(); i++) {
            Notification current = notificationList.get(i);
            if (staffId.equals(current.getEmployeeId())
                    && !Boolean.TRUE.equals(current.getIsRead())) {
                current.setIsRead(Boolean.TRUE);
                total++;
            }
        }
        return total;
    }
}
