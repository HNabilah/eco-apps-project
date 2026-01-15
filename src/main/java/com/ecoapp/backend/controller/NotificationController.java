package com.ecoapp.backend.controller;

import com.ecoapp.backend.entity.Notification;
import com.ecoapp.backend.service.NotificationService;
import com.ecoapp.backend.util.JwtUtil;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final JwtUtil jwtUtil;

    public NotificationController(NotificationService notificationService, JwtUtil jwtUtil) {
        this.notificationService = notificationService;
        this.jwtUtil = jwtUtil;
    }

    // ----------------- Notification Endpoints -----------------
    // --- Create a notification (admin-level) (requires authorization) ---
    @PostMapping
    public ResponseEntity<Map<String, Object>> createNotification(
            @RequestParam("title") String title,
            @RequestParam("message") String message,
            @RequestParam("notificationType") String notificationType,
            @RequestHeader("Authorization") String authHeader
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(notificationService.createNotification(title, message, notificationType, userId));
    }

    // --- Get a notification by ID (public) ---
    @GetMapping("/{notificationId}")
    public ResponseEntity<Notification> getNotificationById(@PathVariable("notificationId") Long notificationId) {
        return notificationService.getById(notificationId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // --- Get all notifications for current user (requires authorization) ---
    @GetMapping("/me")
    public ResponseEntity<List<Notification>> getMyNotifications(
            @RequestHeader("Authorization") String authHeader
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(notificationService.getAllNotifications(userId));
    }

    // --- Mark a notification as read (requires authorization) ---
    @PutMapping("/{notificationId}/read")
    public ResponseEntity<Map<String, Object>> markAsRead(
            @PathVariable("notificationId") Long notificationId,
            @RequestHeader("Authorization") String authHeader
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(notificationService.readNotification(notificationId));
    }

    // --- Delete a notification (requires authorization) ---
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<Map<String, Object>> deleteNotification(
            @PathVariable("notificationId") Long notificationId,
            @RequestHeader("Authorization") String authHeader
    ) {
        Integer userId = validateTokenOrReturnUnauthorized(authHeader);
        if (userId == null) {
            return unauthorizedResponse();
        }

        return ResponseEntity.ok(notificationService.deleteNotification(notificationId));
    }

    // ----------------- Helper Methods -----------------
    private Integer validateTokenOrReturnUnauthorized(String authHeader) {
        try {
            String token = authHeader.replace("Bearer ", "");
            return jwtUtil.getUserIdFromToken(token);
        } catch (Exception e) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private <T> ResponseEntity<T> unauthorizedResponse() {
        return (ResponseEntity<T>) ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of(
                        "success", false,
                        "message", "Invalid or expired token"
                )
        );
    }
}
