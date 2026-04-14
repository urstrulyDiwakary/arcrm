package com.arcrm.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.arcrm.model.Report;
import com.arcrm.service.AuditLogService;
import com.arcrm.service.impl.ReportService;

import jakarta.persistence.criteria.CriteriaBuilder.In;
import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/reports")
public class ReportController {
    @Autowired
    private ReportService reportService;

    @Autowired
    private AuditLogService auditLogService;

    // Add endpoints to handle report-related operations
    // For example, you can add endpoints to create, update, delete, and retrieve
    // reports
    // Example endpoint to get all reports
    @GetMapping
    public List<Report> getAllReports() {
        return reportService.getAllReports();
    }

    // Example endpoint to get a report by ID
    @GetMapping("/{reportId}")
    public Report getReportById(@PathVariable Long reportId) {
        return reportService.getReportById(reportId);
    }

    // Example endpoint to create a new report
    @PostMapping
    public Report createReport(@RequestBody Report report, HttpServletRequest request) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = (auth != null) ? auth.getName() : "Anonymous";
            String device = request.getHeader("User-Agent");
            String ip = request.getRemoteAddr();
            auditLogService.log(
                    username,
                    "Reports", // Module / screen
                    "CREATED", // Action
                    "Created report", // Description (assumes Report has a title)
                    device,
                    ip);
        } catch (Exception e) {
            
        }
        return reportService.createReport(report);
    }

    // Example endpoint to update an existing report
    @PutMapping("/{reportId}")
    public Report updateReport(@PathVariable Long reportId, @RequestBody Report report, HttpServletRequest request) {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = (auth != null) ? auth.getName() : "Anonymous";
            String device = request.getHeader("User-Agent");
            String ip = request.getRemoteAddr();

            auditLogService.log(
                    username,
                    "Reports", // Module / screen
                    "UPDATED", // Action
                    "Updated report", // Description (assumes getTitle() exists)
                    device,
                    ip);
        } catch (Exception e) {
            // TODO: handle exception
        }
        return reportService.updateReport(reportId, report);
    }

    // Example endpoint to get reports by user ID
    @GetMapping("/user/{userId}")
    public List<Report> getReportsByUserId(@PathVariable String userId) {
        return reportService.getReportsByUserId(userId);
    }

    @PostMapping("/generate/{reportId}/{entityName}/{drillDownSize}")
    public ResponseEntity<?> generateReport(@PathVariable Long reportId, @PathVariable String entityName,
            @PathVariable Long drillDownSize,
            @RequestBody Map<String, Object> params) {
        return reportService.generateReport(reportId, entityName, drillDownSize, params);
    }

    @PostMapping("/generateNormalReport/{reportId}/{entityName}")
    public ResponseEntity<?> generateNormalReport(@PathVariable Long reportId, @PathVariable String entityName,
            @RequestParam Integer page, @RequestParam Integer size,
            @RequestParam Integer groupSize, @RequestBody Map<String, Object> params) {
        return reportService.generateReportNormal(reportId, entityName, params, page, size, groupSize);
    }

    @GetMapping("/generateUsageReport/{reportId}/{entityName}")
    public ResponseEntity<?> generateUsageReport(@PathVariable Long reportId, @PathVariable String entityName) {
        // , @RequestBody List<Map<String,String>> params) {
        return reportService.generateReportUsage(reportId, null, entityName);
    }
}
