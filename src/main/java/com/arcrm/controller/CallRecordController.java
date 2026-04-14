package com.arcrm.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.arcrm.model.LeadCallHistory;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import com.arcrm.dto.CallAnalyticsResponse;
import com.arcrm.dto.CallRecordDTO;
import com.arcrm.dto.SearchCriteria;
import com.arcrm.dto.SearchCriteriaList;
import com.arcrm.model.CallRecord;
import com.arcrm.model.CallRecordDataEntity;
import com.arcrm.repository.CallRecordDataEntityRepository;
import com.arcrm.repository.CallRecordRepository;
import com.arcrm.service.AuditLogService;
import com.arcrm.service.impl.CallRecordService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;


/**
 * CallRecordController is a REST controller that provides endpoints for managing and retrieving call records.
 * It supports operations such as fetching all call records, paginated retrieval, basic and advanced search,
 * and downloading call recordings as a ZIP file.
 *
 * This controller interacts with the `CallRecordService` and `CallRecordRepository` to perform the required operations.
 *
 * Annotations:
 * - `@RestController`: Marks this class as a REST controller.
 * - `@RequestMapping("/api/call-records")`: Maps all endpoints in this controller to the `/api/call-records` base URL.
 * - `@CrossOrigin(origins = "*", allowedHeaders = "*")`: Allows cross-origin requests from any origin.
 *
 * Dependencies:
 * - `CallRecordRepository`: Repository for accessing call record data.
 * - `CallRecordService`: Service layer for business logic related to call records.
 */
@RestController
@RequestMapping("/api/call-records")
@Slf4j
public class CallRecordController {

    private final CallRecordDataEntityRepository callRecordDataEntityRepository;
    @Autowired
    private CallRecordRepository callRecordRepository;

    @Autowired
    private CallRecordService callRecordService;

    @Autowired
   	private AuditLogService auditLogService;


    CallRecordController(CallRecordDataEntityRepository callRecordDataEntityRepository) {
        this.callRecordDataEntityRepository = callRecordDataEntityRepository;
    }

    @GetMapping
    public ResponseEntity<List<CallRecordDTO>> getAllCallRecords(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(required = false) List<String> usernames,
            @RequestParam(required = false) String callType) {
                return callRecordService.getAnalytics(startDate, endDate, usernames, callType);
    }

    @PostMapping("/")
    public String createCallRecord(@RequestBody List<CallRecordDataEntity> callRecordDataEntity) {
        if(callRecordDataEntity == null || callRecordDataEntity.isEmpty()) {
            throw new IllegalArgumentException("Call record data cannot be null or empty");
        }
        log.info("Size of callRecordDataEntity : {}",callRecordDataEntity.size());
        if(callRecordDataEntity.size() > 3000) {
            throw new IllegalArgumentException("Only 3000 call record can be created at a time");
        }
        return callRecordService.createCallRecord(callRecordDataEntity);
    }
    

    /**
 * Retrieves a paginated list of call records, with optional sorting and the ability to fetch recordings.
 *
 * Endpoint: `GET /api/call-records/paged`
 *
 * Query Parameters:
 * - `page` (default: 0): The page number to retrieve.
 * - `size` (default: 10): The number of records per page.
 * - `sortBy` (default: "id"): The field to sort by.
 * - `sortDirection` (default: "asc"): The sort direction ("asc" or "desc").
 * - `fetchRecordings` (optional): Whether to include call recordings in the response.
 *
 * Logic:
 * - Delegates the request to the `CallRecordService.getAllCallRecords` method.
 *
 * Returns:
 * - `200 OK`: A paginated list of call records.
 *
 * Example Request:
 * ```
 * GET /api/call-records/paged?page=1&size=20&sortBy=startTime&sortDirection=desc&fetchRecordings=true
 * ```
 */
    @GetMapping("/paged")
    public ResponseEntity<Page<CallRecordDataEntity>> getPagedCallRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection,
            @RequestParam(required = false) boolean fetchRecordings) {
        return ResponseEntity.ok(callRecordService.getAllCallRecords(page, size, sortBy, sortDirection, fetchRecordings));
    }

    /**
 * Performs a basic search for call records based on query parameters.
 *
 * Endpoint: `GET /api/call-records/basic-search`
 *
 * Query Parameters:
 * - Any key-value pair representing the search criteria (e.g., `callerPhoneNo=1234567890`).
 *
 * Logic:
 * - Extracts search parameters from the query string.
 * - Delegates the search to the `CallRecordService.basicSearch` method.
 *
 * Returns:
 * - `200 OK`: A paginated list of call records matching the search criteria.
 *
 * Example Request:
 * ```
 * GET /api/call-records/basic-search?callerPhoneNo=1234567890&lead=Sales
 * ```
 */
    @GetMapping("/basic-search")
    public ResponseEntity<Page<CallRecordDataEntity>> basicSearch(
            @RequestParam Map<String, String> params) {
        return ResponseEntity.ok(callRecordService.basicSearch(params));
    }

    /**
 * Performs an advanced search for call records based on a list of search criteria.
 *
 * Endpoint: `POST /api/call-records/advanced-search`
 *
 * Request Body:
 * - `SearchCriteriaList`: A list of search criteria, where each criterion specifies a field, value, and operation.
 *
 * Query Parameters:
 * - `page` (default: 0): The page number to retrieve.
 * - `size` (default: 10): The number of records per page.
 * - `sortBy` (default: "id"): The field to sort by.
 * - `sortDirection` (default: "asc"): The sort direction ("asc" or "desc").
 * - `fetchRecordings` (optional): Whether to include call recordings in the response.
 *
 * Logic:
 * - Delegates the search to the `CallRecordService.advancedSearch` method.
 *
 * Returns:
 * - `200 OK`: A paginated list of call records matching the search criteria.
 *
 * Example Request:
 * ```
 * POST /api/call-records/advanced-search?page=1&size=20&sortBy=startTime&sortDirection=desc
 * {
 *   "criteriaList": [
 *     { "key": "callerPhoneNo", "value": "1234567890", "operation": "equals" },
 *     { "key": "lead", "value": "Sales", "operation": "like" }
 *   ]
 * }
 * ```
 */
    @PostMapping("/advanced-search")
    public ResponseEntity<Page<CallRecordDataEntity>> advancedSearch(
            @RequestBody SearchCriteriaList criteriaList,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "startTime") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection,
            @RequestParam(required = false) boolean fetchRecordings) {
        log.info("Sort by {} and sort direction {}",sortBy,sortDirection);
        Sort sort = sortDirection.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        return ResponseEntity.ok(callRecordService.advancedSearch(criteriaList, pageable,fetchRecordings));
    }

    /**
 * Downloads call recordings as a ZIP file for the specified call record IDs.
 *
 * Endpoint: `GET /api/call-records/download-recordings`
 *
 * Query Parameters:
 * - `ids` (required): A comma-separated list of call record IDs (UUID format).
 *
 * Logic:
 * - Delegates the request to the `CallRecordService.createRecordingsZip` method.
 * - Returns the ZIP file as a byte array in the response.
 *
 * Returns:
 * - `200 OK`: The ZIP file containing the call recordings.
 * - `500 Internal Server Error`: If an error occurs while creating the ZIP file.
 *
 * Example Request:
 * ```
 * GET /api/call-records/download-recordings?ids=123e4567-e89b-12d3-a456-426614174000,123e4567-e89b-12d3-a456-426614174001
 * ```
 */
    @GetMapping("/download-recordings")
    public ResponseEntity<byte[]> downloadRecordings(@RequestParam String ids, HttpServletRequest request) {
        try {
            byte[] zipData = callRecordService.createRecordingsZip(ids);

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String username = (auth != null) ? auth.getName() : "Anonymous";
            String device = request.getHeader("User-Agent");
            String ip = request.getRemoteAddr();
            auditLogService.log(
                username,
                "Call History",                 // Module
                "DOWNLOADED",                   // Action
                "Downloaded recordings for IDs: " + ids, // Description
                device,
                ip
            );
            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=recordings.zip")
                    .header("Content-Type", "application/zip")
                    .body(zipData);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).build();
        }
    }

    @GetMapping("/{leadId}")
    public ResponseEntity<LeadCallHistory> getLeadCallHistory(@PathVariable Long leadId){
        return ResponseEntity.ok(callRecordService.getAllCallRecordForLead(leadId));
    }

}
