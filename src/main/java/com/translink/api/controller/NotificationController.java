package com.translink.api.controller;

import com.translink.api.dto.ApiResponse;
import com.translink.api.model.Notification;
import com.translink.api.security.UserPrincipal;
import com.translink.api.util.Paging;
import com.translink.api.service.NotificationService;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Notification>>> getNotifications(
            @AuthenticationPrincipal UserPrincipal principal,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "50") int size) {
        Page<Notification> result = notificationService.getUserNotifications(principal.getId(), Paging.of(page, size));
        return ResponseEntity.ok(ApiResponse.paginated(result.getContent(), page, Paging.effectiveSize(size), result.getTotalElements()));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Map<String, Long>>> getUnreadCount(@AuthenticationPrincipal UserPrincipal principal) {
        long count = notificationService.getUnreadCount(principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(Map.of("unreadCount", count)));
    }

    // Toggle read state. Body: { "isRead": true|false }
    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<Notification>> updateNotification(
            @PathVariable String id,
            @RequestBody Map<String, Object> body,
            @AuthenticationPrincipal UserPrincipal principal) {
        boolean isRead = Boolean.TRUE.equals(body.get("isRead"));
        Notification updated = notificationService.setRead(id, principal.getId(), isRead);
        return ResponseEntity.ok(ApiResponse.ok(updated));
    }

    @PostMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Map<String, String>>> markRead(
            @PathVariable String id,
            @AuthenticationPrincipal UserPrincipal principal) {
        notificationService.markAsRead(id, principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(Map.of("message", "Marked as read")));
    }

    @PostMapping("/mark-all-read")
    public ResponseEntity<ApiResponse<Map<String, String>>> markAllRead(@AuthenticationPrincipal UserPrincipal principal) {
        notificationService.markAllAsRead(principal.getId());
        return ResponseEntity.ok(ApiResponse.ok(Map.of("message", "All notifications marked as read")));
    }
}
