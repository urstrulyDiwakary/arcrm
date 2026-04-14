package com.arcrm.service.impl;

import com.arcrm.dto.NotificationPayload;
import com.arcrm.model.NotificationTemplate;
import com.arcrm.model.SenderEmailConfig;
import com.arcrm.repository.SenderEmailConfigRepository;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Properties;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailNotificationSender {

    private final TemplatingService templatingService;

    /**
     * Sends an email notification.
     * @param payload The notification payload containing all details.
     * @param template The NotificationTemplate associated with this notification.
     */
    public String[] sendEmail(Map<String,Object> data, NotificationTemplate template) {
        try {
            JavaMailSender currentMailSender = resolveMailSender(template.getSenderEmailConfig());

            MimeMessage message = currentMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8"); // true for multipart (e.g., HTML)

            String fromEmail = template.getSenderEmail() != null ? template.getSenderEmail() : ((JavaMailSenderImpl) currentMailSender).getUsername();
            helper.setFrom(fromEmail);

            // Determine recipients
            String toRecipient = template.getToMail(); 

            if (toRecipient == null) {
                log.error("Failed to send email: No recipient found for template {}", template.getName());
                throw new IllegalArgumentException("No recipient email address specified.");
            } else if(toRecipient.equalsIgnoreCase("AssignedTo")){
                toRecipient = (String) data.get("assigneeEmail")==null ? (String) data.get("leadOwnerEmail"): (String) data.get("assigneeEmail");
            }
            helper.setTo(toRecipient);

            if (template.getCc() != null) helper.setCc(template.getCc());

            if (template.getBcc() != null) helper.setBcc(template.getBcc());

            String subject = template.getSubject();
            if (subject != null) {
                helper.setSubject(templatingService.processTemplate(subject, data));
            } else {
                 log.warn("Email subject is null for template: {}", template.getName());
            }


            String content = template.getTemplateContent();
            String processedContent = templatingService.processTemplate(content, data);
            helper.setText(processedContent, true); // true for HTML content
            currentMailSender.send(message);
            log.info("Email sent successfully using template '{}' to '{}'", template.getName(), toRecipient);
            return new String[] { processedContent, toRecipient };
        } catch (Exception e) {
            log.error("Failed to send email using template '{}' to '{}': {}", template.getName(), template.getToMail(), e.getMessage(), e);
            // Re-throw or handle specific exceptions for retry mechanisms
            return null;
        }
    }

    /**
     * Resolves the correct JavaMailSender to use, either the default or a specific one from config.
     */
    private JavaMailSender resolveMailSender(SenderEmailConfig config) {
        // If a specific SenderEmailConfig is provided in the template
        if (config != null) {
            return createJavaMailSender(config);
        }

        // Otherwise, use the default configured mail sender
        return null;
    }

    private JavaMailSender createJavaMailSender(SenderEmailConfig config) {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(config.getHost());
        mailSender.setPort(config.getPort());
        mailSender.setUsername(config.getUsername());
        mailSender.setPassword(config.getPassword()); // Remember: Password should be decrypted here!

        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true"); // Or "ssl.enable" depending on port
        props.put("mail.debug", "false"); // Set to true for debugging mail issues

        return mailSender;
    }
}