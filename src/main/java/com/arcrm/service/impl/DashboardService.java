package com.arcrm.service.impl;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arcrm.dto.SearchCriteriaList;
import com.arcrm.model.Template;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

/**
 * Service class for handling dashboard-related operations.
 * Provides methods to generate advanced summaries based on templates and search criteria.
 * 
 * This service interacts with {@link TemplateService} to fetch templates and 
 * {@link LeadService} to perform advanced search operations and retrieve lead data.
 * 
 * Dependencies:
 * - {@link TemplateService}: Used to fetch template details.
 * - {@link LeadService}: Used to perform advanced search operations and retrieve lead data.
 * 
 * Methods:
 * - {@link #advancedSummary(Long, String)}: Generates a summary based on the provided template ID 
 *   and summary type (e.g., record count, expected revenue).
 * 
 * Logging:
 * - Uses SLF4J for logging information and errors.
 */
@Service
@Slf4j
public class DashboardService {
    @Autowired
    private TemplateService templateService;

    @Autowired
    private LeadService leadsService;
    
    public Map<String,String> advancedSummary(Long templateId, String summaryBy) {
        // Fetch the template using templateId
        
        Template template = templateService.getTemplate(templateId);
        if (template == null) {
            throw new IllegalArgumentException("Template not found for ID: " + templateId);
        }
        Map<String, String> resultMap = new HashMap<>();
        // Build search criteria based on the template
        SearchCriteriaList searchCriteria = null;
        try {
            log.info("Template search criteria: {}", template.getSearchCriteriaList());
            ObjectMapper objectMapper = new ObjectMapper();
            searchCriteria = objectMapper.readValue(template.getSearchCriteriaList(), SearchCriteriaList.class);
        } catch (JsonProcessingException e) {
            log.error("Error parsing search criteria JSON: ", e);
            throw new IllegalArgumentException("Error parsing search criteria JSON: " + e.getMessage(), e);
        }

        resultMap.put("recordCount", leadsService.getLeadCountByAdvancedSearch(searchCriteria).toString());
        if ("expectedRevenue".equalsIgnoreCase(summaryBy)) {
            // Return the sum of expected revenue
            BigDecimal expectedRevenue = leadsService.getExpectedRevenueByAdvancedSearch(searchCriteria);
            if (expectedRevenue == null) {
                expectedRevenue = BigDecimal.ZERO; // Handle null case
            }
            resultMap.put(summaryBy, expectedRevenue.toString());
        }
        return resultMap;
    }

}
