package com.thiranx.features.notification;

import com.thiranx.data.dto.Notification;
import com.thiranx.data.repository.ThiranXDB;

import java.util.List;

class NotificationModel {

    private final NotificationView display;

    NotificationModel(NotificationView display) {
        this.display = display;
    }

    List<Notification> getNotifications(Long staffId) {
        return ThiranXDB.getInstance().fetchAlertsFor(staffId);
    }

    int markAllRead(Long staffId) {
        return ThiranXDB.getInstance().updateAlertsAsRead(staffId);
    }
}
