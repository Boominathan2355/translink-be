package com.translink.api.service;

import com.translink.api.exception.ResourceNotFoundException;
import com.translink.api.model.Notification;
import com.translink.api.repository.NotificationRepository;
import com.translink.api.websocket.NotificationSocketHandler;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final NotificationSocketHandler socketHandler;

    public NotificationService(NotificationRepository notificationRepository,
                               NotificationSocketHandler socketHandler) {
        this.notificationRepository = notificationRepository;
        this.socketHandler = socketHandler;
    }

    public Notification create(String tenantId, String recipientUserId, String eventCode, String title, String body, String entityType, String entityId) {
        Notification notification = new Notification(tenantId, recipientUserId, eventCode, title, body, entityType, entityId);
        Notification saved = notificationRepository.save(notification);
        // Push to any tab the recipient has open; a no-op when they are offline.
        socketHandler.push(saved, getUnreadCount(recipientUserId));
        return saved;
    }

    public Page<Notification> getUserNotifications(String userId, Pageable pageable) {
        return notificationRepository.findByRecipientUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    public List<Notification> getUserNotificationsList(String userId) {
        return notificationRepository.findByRecipientUserIdOrderByCreatedAtDesc(userId);
    }

    public long getUnreadCount(String userId) {
        return notificationRepository.countByRecipientUserIdAndIsReadFalse(userId);
    }

    @Transactional
    public void markAsRead(String notificationId, String userId) {
        notificationRepository.findById(notificationId).ifPresent(n -> {
            if (n.getRecipientUserId().equals(userId)) {
                n.setRead(true);
                n.setReadAt(LocalDateTime.now());
                notificationRepository.save(n);
            }
        });
    }

    // Explicit set of the read flag (supports un-reading, unlike markAsRead).
    @Transactional
    public Notification setRead(String notificationId, String userId, boolean read) {
        Notification n = notificationRepository.findById(notificationId)
            .filter(x -> x.getRecipientUserId().equals(userId))
            .orElseThrow(() -> new ResourceNotFoundException("Notification not found: " + notificationId));
        n.setRead(read);
        n.setReadAt(read ? LocalDateTime.now() : null);
        return notificationRepository.save(n);
    }

    @Transactional
    public void markAllAsRead(String userId) {
        List<Notification> list = notificationRepository.findByRecipientUserIdOrderByCreatedAtDesc(userId);
        for (Notification n : list) {
            if (!n.isRead()) {
                n.setRead(true);
                n.setReadAt(LocalDateTime.now());
            }
        }
        notificationRepository.saveAll(list);
    }
}
