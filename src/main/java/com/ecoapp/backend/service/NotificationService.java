package com.ecoapp.backend.service;

import com.ecoapp.backend.dao.NotificationDAO;
import com.ecoapp.backend.dao.UserDAO;
import com.ecoapp.backend.entity.Notification;
import com.ecoapp.backend.entity.User;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class NotificationService {

    private final NotificationDAO notificationDAO;
    private final UserDAO userDAO;

    public NotificationService(NotificationDAO notificationDAO, UserDAO userDAO) {
        this.notificationDAO = notificationDAO;
        this.userDAO = userDAO;
    }

    // --- Create a Notification ---
    public Map<String, Object> createNotification(String title, String message, String notificationType, Integer userId) {
        Map<String, Object> response = new HashMap<>();
        try {
            Notification notification = new Notification();
            notification.setTitle(title);
            notification.setMessage(message);
            User user = userDAO.findById(userId)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            notification.setNotificationType(notificationType);
            notification.setSentAt(LocalDateTime.now());
            notification.setReadStatus(false);
            notification.setUser(user);
            notificationDAO.save(notification);
            response.put("success", true);
            response.put("message", "Notification created successfully");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to create notification");
        }
        return response;
    }

    // --- Delete a Notification ---
    public Map<String, Object> deleteNotification(Long notificationId) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Find the notification from DB
            Notification notification = notificationDAO.findById(notificationId)
                    .orElseThrow(() -> new RuntimeException("Notification not found"));
            
            notificationDAO.delete(notification);
            response.put("success", true);
            response.put("message", "Notification deleted successfully");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to delete notification");
        }
        return response;
    }

    // --- Read a Notification ---
    public Map<String, Object> readNotification(Long notificationId) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Find the notification from DB
            Notification notification = notificationDAO.findById(notificationId)
                    .orElseThrow(() -> new RuntimeException("Notification not found"));
            
            notification.setReadStatus(true);
            notification.setReadAt(LocalDateTime.now());
            notificationDAO.save(notification);
            response.put("success", true);
            response.put("message", "Notification read successfully");
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to read notification");
        }
        return response;
    }

    // --- Get a Notification ---
    public Optional<Notification> getById(Long id) {
        return notificationDAO.findById(id);
    }

    // --- Get All Notification for a user ---
    public List<Notification> getAllNotifications(Integer userId) {
        return notificationDAO.findByUserUserIdOrderBySentAtDesc(userId);
    }
   
}
