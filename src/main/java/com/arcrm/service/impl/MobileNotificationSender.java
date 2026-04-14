package com.arcrm.service.impl;

import com.arcrm.controller.LoginController;
import com.arcrm.model.NotificationTemplate;
import com.google.firebase.messaging.FirebaseMessaging;
import com.google.firebase.messaging.Message;
import com.google.firebase.messaging.Notification;

import com.google.gson.Gson;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class MobileNotificationSender {

    @Autowired
    private TemplatingService templatingService;

    private static Gson gson = new Gson();

    public void sendNotification(Map<String,Object> data, NotificationTemplate template) {
        try {
            
            String title = templatingService.processTemplate(template.getSubject(), data);
            String body = templatingService.processTemplate(template.getTemplateContent(), data);
            Map<String, String> notificationBody = new HashMap<>();
            notificationBody.put("message",body);
            if(data.get("id")!=null)
                notificationBody.put("id",data.get("id").toString());
            if(data.get("module")!=null)
                notificationBody.put("module",data.get("module").toString());
            Notification notification = Notification.builder()
                    .setTitle(title)
                    .setBody(body)
                    .build();

            String userName = template.getToMail();
            if(userName.equalsIgnoreCase("AssignedTo")){
                userName = (String) data.get("assigneeEmail")==null ? (String) data.get("leadOwnerEmail"): (String) data.get("assigneeEmail");
            }
            String fcmToken = LoginController.userFcmTokenMap.get(userName);
            log.info("Fcmtoken : {} Username : {} ", fcmToken,userName);
            Message message = Message.builder()
                    .setToken(fcmToken)
                    .setNotification(notification)
                    .putAllData(notificationBody)
                    .build();

            String response = FirebaseMessaging.getInstance().send(message);
            log.info("Successfully sent message: {}",response);
        } catch (Exception e) {
            log.error("Exception in sendNotification", e);
        }
    }
}
