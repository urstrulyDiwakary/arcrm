package com.arcrm.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcrm.service.impl.DashboardService;
import com.arcrm.service.impl.LeadService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * DashboardController is a REST controller that provides endpoints for 
 * retrieving dashboard-related data and lead statistics.
 * 
 * Endpoints:
 * 
 * 1. /api/dashboard/advancedSummary
 *    - Retrieves an advanced summary based on the provided template ID and summary type.
 *    - HTTP Method: GET
 *    - Parameters:
 *        - templateId (Long): The ID of the template to generate the summary for.
 *        - summaryBy (String): The type of summary to generate.
 *    - Responses:
 *        - 200 OK: Returns a map containing the summary data.
 *        - 400 Bad Request: Returns an error message if input parameters are invalid.
 * 
 * 2. /api/dashboard/getCountByField
 *    - Retrieves the count of leads grouped by a specified field, excluding certain stages.
 *    - HTTP Method: GET
 *    - Parameters:
 *        - fieldName (String): The field to group the count by.
 *        - excludeStage (String): A comma-separated list of stages to exclude.
 *    - Responses:
 *        - 200 OK: Returns a list of objects representing the count by field.
 *        - 400 Bad Request: Returns null if input parameters are invalid.
 * 
 * 3. /api/dashboard/getCountByLeadStage
 *    - Retrieves the count of leads grouped by lead stage.
 *    - HTTP Method: GET
 *    - Parameters: None
 *    - Responses:
 *        - 200 OK: Returns a list of objects representing the count by lead stage.
 *        - 400 Bad Request: Returns null if an error occurs.
 * 
 * Dependencies:
 * - DashboardService: Used to fetch advanced summary data.
 * - LeadService: Used to fetch lead statistics.
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private LeadService leadsService;

    @GetMapping("/advancedSummary")
    public ResponseEntity<Map<String,String>> getAdvancedSummary(@RequestParam Long templateId,
            @RequestParam String summaryBy) {
        try {
            Map<String,String> result = dashboardService.advancedSummary(templateId, summaryBy);
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Invalid input parameters"));
        }
    }

    @GetMapping("/getCountByField")
    public ResponseEntity<List<Object[]>> getCountByField(@RequestParam String fieldName, @RequestParam String excludeStage, 
            @RequestParam(required = false) String allowedStages) {
        try {
            return ResponseEntity.ok(leadsService.getCountByField(fieldName, Arrays.asList(excludeStage.split(",")), 
                    allowedStages != null ? Arrays.asList(allowedStages.split(",")) : null));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    @GetMapping("/getCountByLeadStage")
    public ResponseEntity<List<Object[]>> getCountByLeadStage(){
        try {
            return ResponseEntity.ok(leadsService.getCountByLeadStage());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
}
