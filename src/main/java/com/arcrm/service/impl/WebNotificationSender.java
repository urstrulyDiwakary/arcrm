package com.arcrm.service.impl;

import com.arcrm.dto.NotificationPayload;
import com.arcrm.model.NotificationTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate; // For sending messages via STOMP WebSockets
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
// @RequiredArgsConstructor
@Slf4j
public class WebNotificationSender {

    // SimpMessagingTemplate is used to send messages to specific WebSocket destinations/users
    @Autowired // Optional, in case you don't have WebSocket configured
    private SimpMessagingTemplate messagingTemplate;
    @Autowired
    private TemplatingService templatingService;

    /**
     * Sends an in-app web notification via WebSocket.
     * Assumes recipientIdentifier is a user ID that can be mapped to a WebSocket session.
     * @param payload The notification payload.
     * @param template The NotificationTemplate.
     */
    public void sendWebNotification(Map<String,Object> data, NotificationTemplate template) {
        String userId = template.getToMail();
        if (userId == null || userId.isEmpty()) {
            log.error("Failed to send web notification: No user ID found in payload.");
            throw new IllegalArgumentException("User ID is required for web notifications.");
        }

        try {
            if(userId.equalsIgnoreCase("AssignedTo")){
                userId = (String) data.get("assigneeEmail")==null ? (String) data.get("leadOwnerEmail"): (String) data.get("assigneeEmail");
            }
            // Process template content
            String content =  template.getTemplateContent();
            String processedContent = templatingService.processTemplate(content, data);

            // Prepare the message to be sent to the client
            // You can define a custom DTO for web notifications if needed
            // Map<String, Object> notificationMessage = Map.of(
            //         "type", template.getName(), // Or template.getType().name()
            //         "subject", template.getSubject(),
            //         "message", processedContent,
            //         "data", data // Include any additional data you want to send
            // );


            // Send to a specific user's queue/destination
            // e.g., /user/{userId}/queue/notifications or /topic/notifications/{userId}
            // The actual destination depends on your WebSocket broker configuration
            messagingTemplate.convertAndSendToUser(userId, "/queue/notifications", processedContent);
            if(NotificationService.webNotifications.get(userId) == null) {
                NotificationService.webNotifications.put(userId, new ArrayList<>());
            }
            NotificationService.webNotifications.get(userId).add(template.getModule()+ "#MODULE#" + processedContent);

            log.info("Web notification sent successfully for user '{}' using template '{}'", userId, template.getName());

        } catch (Exception e) {
            log.error("Failed to send web notification for user '{}' using template '{}': {}", userId, template.getName(), e.getMessage(), e);
            throw new RuntimeException("Web notification sending failed for user " + userId, e);
        }
    }
}