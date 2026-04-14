package com.arcrm.service.impl;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcrm.model.NotificationTemplate;
import com.arcrm.model.NotificationType;
import com.arcrm.model.OutBoundMails;
import com.arcrm.model.SenderEmailConfig;
import com.arcrm.repository.NotificationTemplateRepository;
import com.arcrm.repository.UserRepository;
import com.arcrm.service.SenderEmailConfigService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class NotificationService {

    @Autowired
    private NotificationTemplateRepository notificationTemplateRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OutBoundMailService outBoundMailService;

    @Autowired
    private EmailNotificationSender emailNotificationSender;

    @Autowired
    private WebNotificationSender webNotificationSender;

    @Autowired
    private MobileNotificationSender mobileNotificationSender;

    @Autowired
    private TemplatingService templatingService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private SenderEmailConfigService senderEmailConfigService;

    @Value("${support.email}")
    private String supportEmail;

    public static Map<String, List<String>> webNotifications = new ConcurrentHashMap<>() {
        @Override
        public List<String> put(String key, List<String> value) {
            List<String> existingList = super.get(key);
            if (existingList != null) {
                existingList.addAll(value);
                while (existingList.size() > 10) {
                    existingList.remove(0);
                }
                return super.put(key, existingList);
            } else {
                return super.put(key, value.size() > 10 ? value.subList(value.size() - 10, value.size()) : value);
            }
        }
    };

    // Example method to send a notification
    public String sendNotification(Long templateId, Map<String, Object> data) {
        NotificationTemplate template = notificationTemplateRepository.findById(templateId)
                .orElseThrow(
                        () -> new IllegalArgumentException("Notification template '" + templateId + "' not found."));
        if(!template.isActive()) {
            log.warn("Notification template '{}' is inactive. Skipping notification.", template.getName());
            return "Notification template is inactive";
        }
        String[] processedData = null;
        switch (template.getType()) {
            case EMAIL:
                if (!template.isScheduled()) {
                    processedData = emailNotificationSender.sendEmail(data, template);
                }
                if (processedData != null) {
                    insertInOutboundMail(template, data, processedData[0], processedData[1]);
                } else {
                    insertInOutboundMail(template, data, null, null);
                }
                break;
            case WEB:
                if (!template.isScheduled()) {
                    log.info("Sending web notification for template: {}", template.getName());
                    webNotificationSender.sendWebNotification(data, template);
                } else {
                    log.info("Scheduled web notification for template: {}", template.getName());
                    insertInOutboundMail(template, data, null, null);
                }
                break;
            case MOBILE:
                if (!template.isScheduled()) {
                    mobileNotificationSender.sendNotification(data, template);
                } else {
                    log.info("Scheduled mobile notification for template: {}", template.getName());
                    insertInOutboundMail(template, data, null, null);
                }
                break;
            default:
                throw new IllegalArgumentException("Unsupported notification type: " + template.getType());
        }

        return "Notification sent successfully";
    }

    public void insertInOutboundMail(NotificationTemplate template, Map<String, Object> data, String messageContent,
            String toAddress) {
        OutBoundMails outBoundMail = new OutBoundMails();
        outBoundMail.setBccAdress(template.getBcc());
        outBoundMail.setCcAddress(template.getCc());
        outBoundMail.setFromName(
                template.getSenderEmailConfig() != null ? template.getSenderEmailConfig().getEmailAddress() : null);
        outBoundMail.setToAddress(toAddress);
        outBoundMail.setSubject(template.getSubject());
        outBoundMail.setEmailCreatedTime(LocalDateTime.now());
        outBoundMail.setNotificationType(template.getType());
        if(data.get("id")!=null)
            outBoundMail.setModuleId(data.get("id").toString());
        if (template.isScheduled()) {
            LocalDateTime scheduledTime = null;
            deleteOldNotification(template, data);
            try {
                scheduledTime = (data.get("dateOfSchedule") != null
                        ? LocalDateTime.parse(data.get("dateOfSchedule").toString())
                        : LocalDateTime.now());
            } catch (Exception e){
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
                scheduledTime = LocalDateTime.parse(data.get("dateOfSchedule").toString(), formatter);
                log.info("ScheduledTime :: {}", scheduledTime);
            }
            scheduledTime = scheduledTime
                    .plusMinutes(template.getScheduleMinutes() != null ? -template.getScheduleMinutes() : 0);
            outBoundMail.setDate(scheduledTime);
            outBoundMail.setEmailDeliveredTime(scheduledTime);
            updateMailAndToBccAndCcAddresses(outBoundMail, template, data);
        } else {
            outBoundMail.setDate(LocalDateTime.now());
            outBoundMail.setEmailDeliveredTime(LocalDateTime.now());
            outBoundMail.setBody(messageContent);
        }
        outBoundMail.setModule(template.getModule());
        outBoundMail.setReason(template.getName());
        outBoundMail.setStatus(template.isScheduled() ? "SCHEDULED" : toAddress == null ? "FAILED" : "SENT");
        outBoundMail.setCreatedUserName(getCurrentUsername());
        outBoundMailService.createOutBoundMail(outBoundMail);
    }

    private void deleteOldNotification(NotificationTemplate template, Map<String, Object> data) {
        outBoundMailService.deleteScheduledNotifications(template.getName(),
                (Long) data.get("id"));
    }

    private void updateMailAndToBccAndCcAddresses(OutBoundMails outBoundMail, NotificationTemplate template,
            Map<String, Object> data) {
        String toRecipient = template.getToMail();

        if (toRecipient == null) {
            log.error("Failed to send email: No recipient found for template {}", template.getName());
            throw new IllegalArgumentException("No recipient email address specified.");
        } else if (toRecipient.equalsIgnoreCase("AssignedTo")) {
            toRecipient = (String) data.get("assigneeEmail") == null ? (String) data.get("leadOwnerEmail")
                    : (String) data.get("assigneeEmail");
        }
        outBoundMail.setToAddress(toRecipient);

        if (template.getCc() != null)
            outBoundMail.setCcAddress(template.getCc());

        if (template.getBcc() != null)
            outBoundMail.setBccAdress(template.getBcc());

        String subject = template.getSubject();
        if (subject != null) {
            outBoundMail.setSubject(templatingService.processTemplate(subject, data));
        } else {
            log.warn("Email subject is null for template: {}", template.getName());
        }

        String content = template.getTemplateContent();
        String processedContent = templatingService.processTemplate(content, data);
        log.info("content : {} processedContent : {}", content, processedContent);
        outBoundMail.setBody(processedContent);
        outBoundMail.setReason(template.getName());
    }

    private String getCurrentUsername() {
        org.springframework.security.core.Authentication authentication = SecurityContextHolder.getContext()
                .getAuthentication();

        return authentication != null ? userRepository.findByemail(authentication.getName()).getUsername() : "system";
    }

    public void sendWebNotification(Long id) {
        OutBoundMails outBoundMail = outBoundMailService.getOutBoundMailById(id);
        if (outBoundMail != null) {
            messagingTemplate.convertAndSendToUser(
                    outBoundMail.getToAddress(), "/queue/notifications", outBoundMail.getBody());
            if(webNotifications.get(outBoundMail.getToAddress()) == null)
                webNotifications.put(outBoundMail.getToAddress(), List.of());
            webNotifications.get(outBoundMail.getToAddress()).add(outBoundMail.getBody());
            log.info("Web notification sent successfully for OutBoundMails ID: {}", id);
        } else {
            log.error("OutBoundMails with ID {} not found or is not a web notification.", id);
        }
    }

    public void sendMobileNotification(Long id) {
        OutBoundMails outBoundMail = outBoundMailService.getOutBoundMailById(id);
        if (outBoundMail != null && outBoundMail.getNotificationType() == NotificationType.MOBILE) {
            Map<String, Object> data = new HashMap<>();
            data.put("assigneeEmail", outBoundMail.getToAddress());
            data.put("id",outBoundMail.getModuleId());
            data.put("module",outBoundMail.getModule());
            NotificationTemplate template = new NotificationTemplate();
            template.setToMail(outBoundMail.getToAddress());
            template.setSubject(outBoundMail.getSubject());
            template.setTemplateContent(outBoundMail.getBody());
            template.setModule(outBoundMail.getModule());
            mobileNotificationSender.sendNotification(data, template);
            log.info("Mobile notification sent successfully for OutBoundMails ID: {}", id);
        } else {
            log.error("OutBoundMails with ID {} not found or is not a mobile notification.", id);
        }
    }

    public List<String> fetchWebNotifications(String param) {
        if (webNotifications.containsKey(param)) {
            return webNotifications.get(param);
        } else {
            log.warn("No web notifications found for user: {}", param);
            return List.of();
        }
    }

    public String sendMail(Map<String, String> mailRequest) {
        try {
            SenderEmailConfig senderEmailConfig = senderEmailConfigService.findDefaultSenderConfig().get();
            String body = "From : "+mailRequest.get("requester")+ "\n" +mailRequest.get("body");
            NotificationTemplate template = new NotificationTemplate();
            template.setType(NotificationType.EMAIL);
            template.setToMail(supportEmail); // Assuming the email is sent to the default sender's email
            template.setSubject(mailRequest.get("subject"));
            template.setTemplateContent(body);
            template.setSenderEmailConfig(senderEmailConfig); // Assuming no specific sender email config is needed
            template.setActive(true); // Assuming the template is active for sending
            emailNotificationSender.sendEmail(null, template);
            return "Email sent successfully";
        } catch (Exception e) {
            log.error("Failed to send email: {}", e.getMessage(), e);
            return "Failed to send email: " + e.getMessage();
        }
    }
}
