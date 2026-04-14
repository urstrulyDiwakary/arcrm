package com.arcrm.dto;

import com.arcrm.model.NotificationType;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.Map;

/**
 * Payload to be sent to the message queue for asynchronous notification processing.
 */
@Data
@Builder
public class NotificationPayload implements Serializable {
    private String templateName; // Used to fetch the NotificationTemplate
    private String recipientIdentifier; // e.g., email address, user ID, phone number
    private NotificationType type;
    private String customSubject; // Optional: overrides template subject
    private String customContent; // Optional: overrides template content
    private Map<String, Object> templateData; // Data for template personalization (e.g., {"userName": "John Doe"})
    private String specificSenderEmail; // Optional: overrides template's sender config
    private String toMail; // Directly provided recipient email (if not using template/identifier)
    private String cc;
    private String bcc;
    // Add other fields as needed, e.g., push token for mobile
}