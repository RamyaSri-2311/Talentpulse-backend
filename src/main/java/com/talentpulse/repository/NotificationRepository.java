package com.talentpulse.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.talentpulse.entity.Notification;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUserIdOrderByCreatedDateDesc(Long userId);
    List<Notification> findByUserIdAndStatus(Long userId, Notification.Status status);
    long countByUserIdAndStatus(Long userId, Notification.Status status);
}
