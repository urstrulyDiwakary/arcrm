package com.arcrm.service;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arcrm.model.AuditLog;
import com.arcrm.repository.AuditLogRepository;

@Service
public class AuditLogService {

    @Autowired
    private AuditLogRepository auditLogRepository;

    public void log(String user, String screen, String activity, String details, String device, String location) {
        AuditLog log = new AuditLog();
        log.setUser(user);
        log.setScreen(screen);
        log.setActivity(activity);
        log.setDetails(details);
        log.setDevice(device);
        log.setLocation(location);
        log.setTime(LocalDateTime.now());
        try {
            auditLogRepository.save(log);
        } catch (Exception e) {
            e.printStackTrace(); // Check console logs
        }

    }
}
