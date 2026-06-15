package com.talentpulse.service;

import java.util.List;

import com.talentpulse.entity.Notification;

public interface NotificationService {

    /** Convenience used by other modules to raise an in-app alert. */
    void notify(Long userId, String message, Notification.Category category);

    List<Notification> forUser(Long userId);

    long unreadCount(Long userId);

    Notification updateStatus(Long id, Notification.Status status);

    void markAllRead(Long userId);
}
