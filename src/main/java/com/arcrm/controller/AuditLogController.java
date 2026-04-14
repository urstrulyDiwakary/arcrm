package com.arcrm.controller;

import com.arcrm.model.AuditLog;
import com.arcrm.repository.AuditLogRepository;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuditLogController {
    
    private static final Logger logger = LoggerFactory.getLogger(AuditLogController.class);

    @Autowired
    private AuditLogRepository auditLogRepository;

    @GetMapping("/auditlogs")
    public ResponseEntity<List<AuditLog>> getAllAuditLogs() {
        logger.info("Fetching all audit logs (sorted by time descending)");
        try {
            List<AuditLog> logs = auditLogRepository.findAllByOrderByTimeDesc();
            logger.info("Found {} audit logs", logs.size());
            return ResponseEntity.ok(logs);
        } catch (Exception e) {
            logger.error("Error fetching audit logs: ", e);
            throw e;
        }
    }

    @GetMapping("/audit-records/paged")
    public ResponseEntity<Map<String, Object>> getPagedAuditLogs(
            @RequestParam(defaultValue = "25") int size,
            @RequestParam(defaultValue = "0") int page) {
        logger.info("Fetching paged audit logs with page={} and size={}", page, size);
        try {
            Pageable pageable = PageRequest.of(page, size, Sort.by("time").descending());
            Page<AuditLog> auditLogPage = auditLogRepository.findAll(pageable);

            Map<String, Object> response = new HashMap<>();
            response.put("content", auditLogPage.getContent());
            response.put("totalPages", auditLogPage.getTotalPages());
            response.put("totalElements", auditLogPage.getTotalElements());
            response.put("pageable", Map.of(
                "pageNumber", auditLogPage.getNumber(),
                "pageSize", auditLogPage.getSize()
            ));
            response.put("numberOfElements", auditLogPage.getNumberOfElements());

            logger.info("Found {} audit logs for page {}", auditLogPage.getNumberOfElements(), page);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error fetching paged audit logs: ", e);
            throw e;
        }
    }

    @PostMapping("/audit-log")
    public ResponseEntity<String> saveAuditLog(@RequestBody AuditLog log, HttpServletRequest request) {
        String clientIp = log.getLocation();
        if (clientIp == null || clientIp.trim().isEmpty()) {
            clientIp = request.getRemoteAddr();
        }

        log.setLocation(clientIp);
        log.setTime(LocalDateTime.now());
        auditLogRepository.save(log);

        logger.info("Audit log saved for user: {}, activity: {}", log.getUser(), log.getActivity());
        return ResponseEntity.ok("Audit log saved");
    }

    @GetMapping("/logs")
    public ResponseEntity<List<AuditLog>> getLogs() {
        logger.info("Fetching all logs via /api/logs endpoint");
        return getAllAuditLogs();
    }
}