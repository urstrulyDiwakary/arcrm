package com.arcrm.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Represents a configurable sender email address with its SMTP details.
 */
@Entity
@Table(name = "sender_email_configs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SenderEmailConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String emailAddress; // The email address that will be used as the sender

    @Column(nullable = false)
    private String host; // SMTP host, e.g., "smtp.gmail.com"

    @Column(nullable = false)
    private Integer port; // SMTP port, e.g., 587 for TLS, 465 for SSL

    @Column(nullable = false)
    private String username; // SMTP username, often the email address itself

    @Column(nullable = false)
    private String password; // SMTP password or app-specific password (sensitive!)

    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean defaultSender = false; // Flag to indicate if this is the default sender for the application
}