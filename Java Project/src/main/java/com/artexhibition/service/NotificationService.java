package com.artexhibition.service;

import com.artexhibition.model.Notification;
import com.artexhibition.model.Role;
import com.artexhibition.model.User;
import com.artexhibition.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    public List<Notification> getUserNotifications(User user) {
        return notificationRepository.findForUser(user, user.getRole());
    }

    public long getUnreadCount(User user) {
        return notificationRepository.countUnreadForUser(user, user.getRole());
    }

    @Transactional
    public void markAsRead(Long notificationId, User user) {
        notificationRepository.findById(notificationId).ifPresent(n -> {
            if (n.getUser() == null || n.getUser().getId().equals(user.getId())) {
                n.setReadStatus(true);
                notificationRepository.save(n);
            }
        });
    }

    @Transactional
    public Notification sendUserNotification(User user, String title, String message, String link) {
        Notification notification = new Notification(user, title, message, link);
        return notificationRepository.save(notification);
    }

    @Transactional
    public Notification broadcastNotification(Role targetRole, String title, String message, String link) {
        Notification notification = Notification.broadcast(targetRole, title, message, link);
        return notificationRepository.save(notification);
    }
}
