package com.thiranxpro.features.notification;

import com.thiranxpro.data.dto.Employee;
import com.thiranxpro.data.dto.Notification;
import com.thiranxpro.data.repository.ThiranXProDB;
import com.thiranxpro.features.task.detail.TaskDetailView;
import com.thiranxpro.util.ConsoleInput;
import com.thiranxpro.util.ParseHelper;

import java.util.List;
import java.util.Scanner;

public class NotificationView {

    private final Employee employee;
    private final NotificationModel notificationModel;
    private final Scanner scanner;

    public NotificationView(Employee employee) {
        this.employee = employee;
        this.notificationModel = new NotificationModel(this);
        this.scanner = ConsoleInput.getScanner();
    }

    public void init() {
        while (true) {
            System.out.println("\n--- Notifications ---");
            List<Notification> notifications = notificationModel.getNotifications(employee.getId());
            if (notifications.isEmpty()) {
                System.out.println("No notifications.");
                return;
            } else {
                for (int i = 0; i < notifications.size(); i++) {
                    Notification n = notifications.get(i);
                    String status = n.getIsRead() ? "[Read]" : "[New]";
                    System.out.println((i + 1) + ". " + status + " [" + ParseHelper.formatDateTime(n.getCreatedTime()) + "] " + n.getMessage());
                }
                notificationModel.markAsRead(employee.getId());
            }
            
            System.out.print("\nEnter notification number to view task (or 0 to back): ");
            Integer choice = ParseHelper.parseNonNegativeInt(scanner.nextLine());
            if (choice == null || choice == 0) return;
            
            if (choice > 0 && choice <= notifications.size()) {
                Notification selected = notifications.get(choice - 1);
                if (selected.getTaskId() != null) {
                    new TaskDetailView(employee, selected.getTaskId()).init();
                } else {
                    System.out.println("No task linked to this notification.");
                }
            } else {
                System.out.println("Invalid choice.");
            }
        }
    }
}
