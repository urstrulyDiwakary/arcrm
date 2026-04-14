package com.arcrm.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.arcrm.dto.SearchCriteriaList;
import com.arcrm.model.WebhookLogs;
import com.arcrm.service.WebhookLogsService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/webhook-logs")
@Slf4j
public class WebhookLogsController {
    @Autowired
    private WebhookLogsService webhookLogsService;

	@PostMapping("/advanced-search")
	public ResponseEntity<Page<WebhookLogs>> advancedSearch(
			@RequestBody SearchCriteriaList searchCriteriaList,
			@RequestParam(required = false, defaultValue = "0") int page,
			@RequestParam(required = false, defaultValue = "10") int size,
			@RequestParam(required = false, defaultValue = "id") String sortBy,
			@RequestParam(required = false, defaultValue = "desc") String sortDirection) {
		log.info("Inside advancedSearch");
                try {
			Pageable pageable = PageRequest.of(page, size);
			if (sortDirection.equalsIgnoreCase("desc")) {
				pageable = PageRequest.of(page, size, org.springframework.data.domain.Sort.by(sortBy).descending());
			} else {
				pageable = PageRequest.of(page, size, org.springframework.data.domain.Sort.by(sortBy).ascending());
			}
			Page<WebhookLogs> webhookLogs = webhookLogsService.advancedSearch(searchCriteriaList, pageable);
			// if (leads.isEmpty()) {
			// 	return ResponseEntity.noContent().build();
			// }
            log.info("Page object : {}",webhookLogs);
			return ResponseEntity.ok(webhookLogs);
		} catch (Exception e) {
			log.error("Exception in advancedSearch : ",e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(null);
		}
	}

}
