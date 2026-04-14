package com.arcrm.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcrm.service.impl.NotificationService;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;



@RestController
@RequestMapping("/api/send-notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;
    
    @PostMapping("/{templateId}")
    public String sendNotification(@PathVariable Long templateId, @RequestBody Map<String,Object> data) {
        return notificationService.sendNotification(templateId, data);
    }

    @GetMapping("/web/{id}")
    public String sendWebNotification(@PathVariable Long id) {
        notificationService.sendWebNotification(id);
        return "Web notification sent successfully!";
    }

    @GetMapping("/mobile/{id}")
    public String sendMobileNotification(@PathVariable Long id) {
        notificationService.sendMobileNotification(id);
        return "Mobile notification sent successfully!";
    }

    @PostMapping("/sendMail")
    public String sendMail(@RequestBody Map<String,String> mailRequest) {
        return notificationService.sendMail(mailRequest);
    }
    


    @GetMapping("/fetch-web-notifications")
    public ResponseEntity<List<String>> fetchWebNotifcations(@RequestParam String username) {
        return ResponseEntity.ok(notificationService.fetchWebNotifications(username));
    }
    

    
}
