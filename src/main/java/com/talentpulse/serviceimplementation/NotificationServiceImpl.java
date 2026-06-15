package com.talentpulse.serviceimplementation;

import com.talentpulse.common.ResourceNotFoundException;
import com.talentpulse.entity.Notification;
import com.talentpulse.repository.NotificationRepository;
import com.talentpulse.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository repository;

    /** Convenience used by other modules to raise an in-app alert. */
    @Override
    public void notify(Long userId, String message, Notification.Category category) {
        if (userId == null) return;
        repository.save(Notification.builder()
                .userId(userId)
                .message(message)
                .category(category)
                .status(Notification.Status.UNREAD)
                .build());
    }

    @Override
    public List<Notification> forUser(Long userId) {
        return repository.findByUserIdOrderByCreatedDateDesc(userId);
    }

    @Override
    public long unreadCount(Long userId) {
        return repository.countByUserIdAndStatus(userId, Notification.Status.UNREAD);
    }

    @Override
    public Notification updateStatus(Long id, Notification.Status status) {
        Notification n = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Notification", id));
        n.setStatus(status);
        return repository.save(n);
    }

    @Override
    public void markAllRead(Long userId) {
        List<Notification> unread = repository.findByUserIdAndStatus(userId, Notification.Status.UNREAD);
        unread.forEach(n -> n.setStatus(Notification.Status.READ));
        repository.saveAll(unread);
    }
}
