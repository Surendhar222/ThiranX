package com.thiranx.features.notification;

import com.thiranx.data.dto.Employee;
import com.thiranx.data.dto.Notification;
import com.thiranx.util.ConsoleInput;
import com.thiranx.util.ParseHelper;

import java.util.List;
import java.util.Scanner;

public class NotificationView {

    private final NotificationModel engine;
    private final Scanner reader;
    private final Employee loggedInStaff;

    public NotificationView(Employee loggedInStaff) {
        this.engine = new NotificationModel(this);
        this.reader = ConsoleInput.getScanner();
        this.loggedInStaff = loggedInStaff;
    }

    public void init() {
        System.out.println();
        System.out.println("Notifications");
        Long staffId = (loggedInStaff == null) ? null : loggedInStaff.getId();
        List<Notification> alerts = engine.getNotifications(staffId);
        if (alerts.isEmpty()) {
            System.out.println("You have no notifications.");
            System.out.print("Press Enter to return: ");
            reader.nextLine();
            return;
        }

        int newCount = 0;
        for (int i = 0; i < alerts.size(); i++) {
            Notification item = alerts.get(i);
            boolean isNew = !Boolean.TRUE.equals(item.getIsRead());
            if (isNew) newCount++;
            String statusMarker = isNew ? "*" : " ";
            System.out.println((i + 1) + ". [" + statusMarker + "] "
                    + ParseHelper.formatDateTime(item.getCreatedTime())
                    + " | " + labelOf(item.getType())
                    + " | " + nonNull(item.getMessage()));
        }

        if (newCount > 0) {
            System.out.print("Mark all as read? (Y/N): ");
            if (ParseHelper.isYes(reader.nextLine())) {
                int updated = engine.markAllRead(staffId);
                System.out.println(updated + " notification(s) marked as read.");
            }
        } else {
            System.out.print("Press Enter to return: ");
            reader.nextLine();
        }
    }

    private String nonNull(String text) {
        return text == null ? "-" : text;
    }

    private String labelOf(Enum<?> val) {
        return val == null ? "-" : val.name();
    }
}
