package com.artexhibition.controller;

import com.artexhibition.dto.ApiResponse;
import com.artexhibition.model.Notification;
import com.artexhibition.model.User;
import com.artexhibition.security.SecurityUtils;
import com.artexhibition.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Notification>>> getNotifications() {
        User currentUser = SecurityUtils.getCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(notificationService.getUserNotifications(currentUser)));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUnreadCount() {
        User currentUser = SecurityUtils.getCurrentUserOrNull();
        long count = currentUser != null ? notificationService.getUnreadCount(currentUser) : 0;
        Map<String, Long> res = new HashMap<>();
        res.put("unreadCount", count);
        return ResponseEntity.ok(ApiResponse.ok(res));
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(@PathVariable Long id) {
        User currentUser = SecurityUtils.getCurrentUser();
        notificationService.markAsRead(id, currentUser);
        return ResponseEntity.ok(ApiResponse.ok("Marked as read", null));
    }
}
