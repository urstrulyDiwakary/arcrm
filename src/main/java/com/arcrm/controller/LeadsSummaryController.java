package com.arcrm.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcrm.model.LeadsSummary;
import com.arcrm.service.impl.LeadsSummaryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;

@RestController
@RequestMapping("/api/leadsSummary")
public class LeadsSummaryController {
    
    @Autowired
    private LeadsSummaryService leadsSummaryService;
    
    @GetMapping("/getAll")
    public List<LeadsSummary> getAll() {
        return leadsSummaryService.getAllLeadsSummary();
    }

    @GetMapping("/get/{id}")
    public List<LeadsSummary> getById(@PathVariable String id) {
        return leadsSummaryService.getBySummaryId(id);
    }

    @PostMapping("/create")
    public LeadsSummary create(@RequestBody LeadsSummary request) {
        return leadsSummaryService.createLeadsSummary(request);
    }

    @PostMapping("/createMultiple")
    public List<LeadsSummary> createMultiple(@RequestBody List<LeadsSummary> request) {
        return leadsSummaryService.createLeadsSummaries(request);
    }

    @PutMapping("/update/{id}")
    public LeadsSummary update(@PathVariable Long id, @RequestBody LeadsSummary request) {
        return leadsSummaryService.updateLeadsSummary(id, request);
    }

    @DeleteMapping("/delete")
    public void delete(@RequestBody List<Long> ids) {
        leadsSummaryService.deleteLeadsSummaries(ids);
    }
}
