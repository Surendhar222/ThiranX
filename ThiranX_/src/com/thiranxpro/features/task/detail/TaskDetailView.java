package com.thiranxpro.features.task.detail;

import com.thiranxpro.data.dto.Comment;
import com.thiranxpro.data.dto.Employee;
import com.thiranxpro.data.dto.Project;
import com.thiranxpro.data.dto.Task;
import com.thiranxpro.features.task.status.TaskStatusUpdateView;
import com.thiranxpro.util.ConsoleInput;
import com.thiranxpro.util.ParseHelper;

import java.util.List;
import java.util.Scanner;

public class TaskDetailView {

    private final Employee employee;
    private final Long taskId;
    private final TaskDetailModel taskDetailModel;
    private final Scanner scanner;

    public TaskDetailView(Employee employee, Long taskId) {
        this.employee = employee;
        this.taskId = taskId;
        this.taskDetailModel = new TaskDetailModel(this);
        this.scanner = ConsoleInput.getScanner();
    }

    public void init() {
        Task task = taskDetailModel.getTask(taskId);
        if (task == null) {
            System.out.println("Task not found.");
            return;
        }

        while (true) {
            showTaskDetails(task);
            showComments(task);

            System.out.println("\nActions:");
            System.out.println("1. Update Status");
            System.out.println("2. Add Comment");
            System.out.println("3. Re-assign Task");
            System.out.println("4. Back");
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    new TaskStatusUpdateView(employee, task).init();
                    task = taskDetailModel.getTask(taskId); // Refresh
                    break;
                case "2":
                    addComment(task);
                    break;
                case "3":
                    reassignTask(task);
                    task = taskDetailModel.getTask(taskId); // Refresh
                    break;
                case "4":
                    return;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    private void showTaskDetails(Task task) {
        System.out.println("\n--- Task Details ---");
        System.out.println("ID: " + task.getId());
        System.out.println("Title: " + task.getTitle());
        System.out.println("Description: " + task.getDescription());
        System.out.println("Status: " + task.getStatus());
        System.out.println("Priority: " + task.getPriority());
        System.out.println("Due Date: " + ParseHelper.formatDate(task.getDueDate()));

        Project project = taskDetailModel.getProject(task.getProjectId());
        if (project != null) {
            System.out.println("Project: " + project.getName());
        }

        Employee assignedTo = taskDetailModel.getEmployee(task.getAssignedTo());
        System.out.println("Assigned To: " + (assignedTo != null ? assignedTo.getName() : "Unassigned"));
        System.out.println("--------------------");
    }

    private void showComments(Task task) {
        List<Comment> comments = taskDetailModel.getComments(task.getId());
        System.out.println("\nComments:");
        if (comments.isEmpty()) {
            System.out.println("No comments yet.");
        } else {
            for (Comment c : comments) {
                Employee author = taskDetailModel.getEmployee(c.getAuthorId());
                System.out.println("[" + ParseHelper.formatDateTime(c.getCreatedAt()) + "] "
                        + (author != null ? author.getName() : "Unknown") + ": " + c.getContent());
            }
        }
    }

    private void addComment(Task task) {
        System.out.print("Enter your comment: ");
        String content = scanner.nextLine().trim();
        if (content.isEmpty()) return;

        Comment comment = new Comment();
        comment.setTaskId(task.getId());
        comment.setAuthorId(employee.getId());
        comment.setContent(content);

        taskDetailModel.addComment(comment);
    }

    private void reassignTask(Task task) {
        List<Employee> eligible = taskDetailModel.getEligibleForReassignment(employee);
        if (eligible.isEmpty()) {
            System.out.println("No eligible employees found for re-assignment (must be a teammate or reportee).");
            return;
        }

        System.out.println("\nSelect employee to re-assign:");
        for (int i = 0; i < eligible.size(); i++) {
            System.out.println((i + 1) + ". " + eligible.get(i).getName() + " (" + eligible.get(i).getEmployeeId() + ")");
        }
        System.out.print("Choose employee (or 0 to cancel): ");
        Integer choice = ParseHelper.parseNonNegativeInt(scanner.nextLine());
        if (choice != null && choice > 0 && choice <= eligible.size()) {
            taskDetailModel.reassignTask(task, eligible.get(choice - 1).getId(), employee);
        }
    }

    void onCommentAdded() {
        System.out.println("Comment added successfully.");
    }

    void onTaskReassigned() {
        System.out.println("Task re-assigned successfully.");
    }
}
