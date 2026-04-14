package com.arcrm.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.arcrm.dto.LeadData;
import com.arcrm.dto.SearchCriteriaList;
import com.arcrm.model.FacebookLeadLog;
import com.arcrm.service.impl.FacebookLeadLogsService;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.PostMapping;


@RestController
@RequestMapping("/api/facebook-lead-logs")
public class FacebookLeadLogsController {

    @Autowired
    FacebookLeadLogsService facebookLeadLogsService;

    @PostMapping("/create")
    public void createFaceBookLogs(@RequestParam String id ,@RequestBody LeadData leadData, HttpServletRequest request) {
        try {
            facebookLeadLogsService.createFacebookLeadLog(id, leadData, request);
        } catch (Exception e) {
            e.printStackTrace(); 
        }   
    }

    
    
    @GetMapping("/search")
    public ResponseEntity<Page<FacebookLeadLog>> search(
			@RequestBody SearchCriteriaList searchCriteriaList,
			@RequestParam(required = false, defaultValue = "0") int page,
			@RequestParam(required = false, defaultValue = "10") int size,
			@RequestParam(required = false, defaultValue = "leadId") String sortBy,
			@RequestParam(required = false, defaultValue = "desc") String sortDirection) {
        try {
            Pageable pageable = PageRequest.of(page, size);
			if (sortDirection.equalsIgnoreCase("desc")) {
				pageable = PageRequest.of(page, size, org.springframework.data.domain.Sort.by(sortBy).descending());
			} else {
				pageable = PageRequest.of(page, size, org.springframework.data.domain.Sort.by(sortBy).ascending());
			}
            return ResponseEntity.ok(facebookLeadLogsService.advancedSearch(searchCriteriaList, pageable));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
