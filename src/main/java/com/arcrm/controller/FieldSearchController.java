package com.arcrm.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcrm.dto.SearchCriteriaList;
import com.arcrm.service.impl.FieldSearchService;
import com.google.api.Page;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;



@RestController
@RequestMapping("/api/fieldSearch")
public class FieldSearchController {
    @Autowired
    private FieldSearchService fieldSearchService;
    
    @GetMapping("/{entityName}/{fieldId}/{value}")
    public ResponseEntity<List<String>> fieldSearch(
            @PathVariable String entityName,
            @PathVariable String fieldId,
            @PathVariable String value) {
        return fieldSearchService.fieldSearch(entityName, fieldId, value);
    }

    @PostMapping("/advancedSearch/{entityName}")
    public ResponseEntity<Map<String, Object>> advancedSearch(
            @PathVariable String entityName,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int size,
            @RequestParam(required = false, defaultValue = "id") List<String> sortBy,
            @RequestParam(required = false, defaultValue = "desc") String sortDirection,
            @RequestBody SearchCriteriaList searchCriteria) {
        Sort sort = sortDirection.equalsIgnoreCase("desc") 
                ? Sort.by(sortBy.toArray(new String[0])).descending() 
                : Sort.by(sortBy.toArray(new String[0])).ascending();
        Pageable pageable = PageRequest.of(page-1, size, sort);
        
        return fieldSearchService.advancedSearch(entityName, searchCriteria, pageable);
    }
    
    
}
