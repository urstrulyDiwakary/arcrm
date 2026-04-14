package com.arcrm.controller;

import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.arcrm.dto.SearchCriteriaList;
import com.arcrm.model.Lead;
import com.arcrm.model.LeadImportHistory;
import com.arcrm.service.impl.ImportLogService;

@RestController
@RequestMapping("/api/import-log")
public class ImportLogController {
    @Autowired
    private ImportLogService importLogService;

	@PostMapping("/advanced-search")
	public ResponseEntity<Page<LeadImportHistory>> advancedSearch(
			@RequestBody SearchCriteriaList searchCriteriaList,
			@RequestParam(required = false, defaultValue = "0") int page,
			@RequestParam(required = false, defaultValue = "10") int size,
			@RequestParam(required = false, defaultValue = "id") String sortBy,
			@RequestParam(required = false, defaultValue = "desc") String sortDirection) {
		try {
			Pageable pageable = PageRequest.of(page, size);
			if (sortDirection.equalsIgnoreCase("desc")) {
				pageable = PageRequest.of(page, size, org.springframework.data.domain.Sort.by(sortBy).descending());
			} else {
				pageable = PageRequest.of(page, size, org.springframework.data.domain.Sort.by(sortBy).ascending());
			}
			return ResponseEntity.ok(importLogService.advancedSearch(searchCriteriaList, pageable));
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(null);
		}
	}

	@GetMapping("/basic-search")
    public ResponseEntity<Page<LeadImportHistory>> basicSearch(
            @RequestParam Map<String, String> params) {
        return ResponseEntity.ok(importLogService.basicSearch(params));
    }
}
