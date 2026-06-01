package com.thiranxpro.features.notification;

import com.thiranxpro.data.dto.Notification;
import com.thiranxpro.data.repository.ThiranXProDB;

import java.util.List;

class NotificationModel {

    private final NotificationView notificationView;

    NotificationModel(NotificationView notificationView) {
        this.notificationView = notificationView;
    }

    List<Notification> getNotifications(Long employeeId) {
        return ThiranXProDB.getInstance().getNotificationsFor(employeeId);
    }

    void markAsRead(Long employeeId) {
        ThiranXProDB.getInstance().markNotificationsRead(employeeId);
    }
}
