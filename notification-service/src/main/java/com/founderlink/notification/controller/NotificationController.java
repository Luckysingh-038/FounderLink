//package com.founderlink.notification.controller;
//
//import com.founderlink.notification.dto.NotificationResponse;
//import com.founderlink.notification.service.NotificationService;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.List;
//
//@RestController
//@RequestMapping("/notifications")
//public class NotificationController {
//
//    // Logger
//    private static final Logger logger = LoggerFactory.getLogger(NotificationController.class);
//
//    @Autowired
//    private NotificationService notificationService;
//
//    // Get all notifications
//    @GetMapping
//    public ResponseEntity<List<NotificationResponse>> getAllNotifications() {
//        logger.info("GET /notifications called");
//        return ResponseEntity.ok(notificationService.getAllNotifications());
//    }
//
//    // Get notifications by user
//    @GetMapping("/user/{userId}")
//    public ResponseEntity<List<NotificationResponse>> getByUser(
//            @PathVariable Long userId) {
//        logger.info("GET /notifications/user/{} called", userId);
//        return ResponseEntity.ok(notificationService.getNotificationsByUser(userId));
//    }
//
//    // Get unread notifications by user
//    @GetMapping("/user/{userId}/unread")
//    public ResponseEntity<List<NotificationResponse>> getUnread(
//            @PathVariable Long userId) {
//        logger.info("GET /notifications/user/{}/unread called", userId);
//        return ResponseEntity.ok(notificationService.getUnreadNotifications(userId));
//    }
//
//    // Mark notification as read
//    @PutMapping("/{id}/read")
//    public ResponseEntity<NotificationResponse> markAsRead(
//            @PathVariable Long id) {
//        logger.info("PUT /notifications/{}/read called", id);
//        return ResponseEntity.ok(notificationService.markAsRead(id));
//    }
//
//    // Get notifications by event type
//    @GetMapping("/event/{eventType}")
//    public ResponseEntity<List<NotificationResponse>> getByEventType(
//            @PathVariable String eventType) {
//        logger.info("GET /notifications/event/{} called", eventType);
//        return ResponseEntity.ok(notificationService.getByEventType(eventType));
//    }
//}


package com.founderlink.notification.controller;

import com.founderlink.notification.dto.NotificationResponse;
import com.founderlink.notification.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/notifications")
@Tag(name = "Notification",
    description = "APIs for managing notifications. " +
        "Events: STARTUP_CREATED, INVESTMENT_CREATED, " +
        "TEAM_INVITE_SENT, PAYMENT_SUCCESS")
@SecurityRequirement(name = "Bearer Authentication")
public class NotificationController {

    private static final Logger logger =
        LoggerFactory.getLogger(NotificationController.class);

    @Autowired
    private NotificationService notificationService;

    @Operation(
        summary = "Get all notifications",
        description = "Get all notifications in system"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ List of notifications")
    @GetMapping
    public ResponseEntity<?> getAllNotifications() {
        try {
            logger.info("GET /notifications called");
            return ResponseEntity.ok(
                notificationService.getAllNotifications());
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body("Error: " + e.getMessage());
        }
    }

    @Operation(
        summary = "Get by user",
        description = "Get all notifications for a user"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ List of notifications")
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getByUser(
            @Parameter(description = "User ID", required = true)
            @PathVariable Long userId) {
        try {
            logger.info("GET /notifications/user/{} called", userId);
            return ResponseEntity.ok(
                notificationService.getNotificationsByUser(userId));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body("Error: " + e.getMessage());
        }
    }
    @Operation(
        summary = "Get unread notifications",
        description = "Get all unread notifications for a user"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ List of unread notifications")
    @GetMapping("/user/{userId}/unread")
    public ResponseEntity<?> getUnread(
            @Parameter(description = "User ID", required = true)
            @PathVariable Long userId) {
        try {
            logger.info("GET /notifications/user/{}/unread called",
                userId);
            return ResponseEntity.ok(
                notificationService.getUnreadNotifications(userId));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body("Error: " + e.getMessage());
        }
    }

    @Operation(
        summary = "Mark as read",
        description = "Mark notification as read"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200",
            description = "✅ Notification marked read"),
        @ApiResponse(responseCode = "404",
            description = "❌ Notification not found")
    })
    @PutMapping("/{id}/read")
    public ResponseEntity<?> markAsRead(
            @Parameter(description = "Notification ID",
                required = true)
            @PathVariable Long id) {
        try {
            logger.info("PUT /notifications/{}/read called", id);
            return ResponseEntity.ok(
                notificationService.markAsRead(id));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body("Error: " + e.getMessage());
        }
    }

    @Operation(
        summary = "Get by event type",
        description = "Get notifications by event type: " +
            "STARTUP_CREATED / INVESTMENT_CREATED / " +
            "TEAM_INVITE_SENT / PAYMENT_SUCCESS"
    )
    @ApiResponse(responseCode = "200",
        description = "✅ List of notifications")
    @GetMapping("/event/{eventType}")
    public ResponseEntity<?> getByEventType(
            @Parameter(description = "Event type", required = true)
            @PathVariable String eventType) {
        try {
            logger.info("GET /notifications/event/{} called",
                eventType);
            return ResponseEntity.ok(
                notificationService.getByEventType(eventType));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body("Error: " + e.getMessage());
        }
    }
}