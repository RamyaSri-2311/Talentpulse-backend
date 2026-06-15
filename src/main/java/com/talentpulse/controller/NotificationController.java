package com.talentpulse.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.talentpulse.config.SecurityUtils;
import com.talentpulse.entity.Notification;
import com.talentpulse.service.NotificationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService service;

    @GetMapping
    public List<Notification> mine() {
        return service.forUser(SecurityUtils.currentUserId());
    }

    @GetMapping("/unread-count")
    public Map<String, Long> unreadCount() {
        return Map.of("count", service.unreadCount(SecurityUtils.currentUserId()));
    }

    @PatchMapping("/{id}/status")
    public Notification updateStatus(@PathVariable Long id, @RequestParam Notification.Status status) {
        return service.updateStatus(id, status);
    }

    @PostMapping("/mark-all-read")
    public void markAllRead() {
        service.markAllRead(SecurityUtils.currentUserId());
    }
}
