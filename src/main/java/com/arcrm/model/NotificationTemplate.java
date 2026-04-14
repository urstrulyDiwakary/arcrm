package com.arcrm.model;

// src/main/java/com/example/notificationtemplateapp/model/NotificationTemplate.java

import jakarta.persistence.*; // Use jakarta.persistence for Spring Boot 3+
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a configurable notification template.
 * This entity stores all the details required to define a specific type of notification.
 */
@Entity
@Table(name = "notification_templates") // Defines the table name in the database
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationTemplate {

    @Id // Marks this field as the primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increments the ID
    private Long id;

    @Column(nullable = false, unique = true) // Name must be present and unique
    private String name;

    @Enumerated(EnumType.STRING) // Stores enum as String in DB (e.g., "EMAIL", "WEB")
    @Column(nullable = false)
    private NotificationType type;

    @Column(nullable = false, columnDefinition = "TEXT") // Template content can be long
    private String templateContent;

    @Column // Subject for email notifications (optional)
    private String subject;

    @Column(nullable = false) // Whether the notification is scheduled or triggered synchronously
    private boolean scheduled;

    @Column // Details about the schedule (e.g., CRON expression, "15 minutes before task")
    private Long scheduleMinutes;

    @Column // Optional: Specific sender email address for this template (overrides default)
    private String senderEmail;

    @Column(name="to_mail") // Optional: If recipientType is SPECIFIC_EMAIL, this holds the email address
    private String toMail;

    @Column
    private String cc; // Optional: CC email addresses for the notification
    
    @Column
    private String bcc; // Optional: BCC email addresses for the notification

    @Column(nullable = false) // Whether the template is active and can be used
    private boolean active = true; // Default to active

    @ManyToOne // Use LAZY to avoid fetching config unless explicitly needed
    @JoinColumn(name = "sender_config_id") // This will be the foreign key column in notification_templates table
    private SenderEmailConfig senderEmailConfig; // Link to the sender email configuration

    @Column
    private String module;
}
