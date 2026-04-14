package com.arcrm.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arcrm.model.LeadsSummary;
import com.arcrm.repository.LeadsSummaryRepository;

import jakarta.transaction.Transactional;

@Service
public class LeadsSummaryService {
    @Autowired
    private LeadsSummaryRepository leadsSummaryRepository;

    @Transactional
    public List<LeadsSummary> getBySummaryId(String id) {
        return leadsSummaryRepository.findBySummaryId(id);
    }

    public LeadsSummary updateLeadsSummary(Long id, LeadsSummary updatedLead) {
        LeadsSummary existingLeadsSummary = leadsSummaryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Lead summary not found for id: " + id));
        existingLeadsSummary.setSummaryName(updatedLead.getSummaryName());
        existingLeadsSummary.setSummaryBy(updatedLead.getSummaryBy());
        existingLeadsSummary.setSummaryTemplateBgColor(updatedLead.getSummaryTemplateBgColor());
        existingLeadsSummary.setSummaryTemplateName(updatedLead.getSummaryTemplateName());
        existingLeadsSummary.setTemplateId(updatedLead.getTemplateId());

        // Update other fields as necessary
        return leadsSummaryRepository.save(existingLeadsSummary);
    }

    public LeadsSummary createLeadsSummary(LeadsSummary leadsSummary) {
        return leadsSummaryRepository.save(leadsSummary);
    }

    public List<LeadsSummary> createLeadsSummaries(List<LeadsSummary> leadsSummaries) {
        return leadsSummaryRepository.saveAll(leadsSummaries);
    }

    public void deleteLeadsSummary(Long id) {
        if (!leadsSummaryRepository.existsById(id)) {
            throw new IllegalArgumentException("Lead summary not found for id: " + id);
        }
        leadsSummaryRepository.deleteById(id);
    }

    public List<LeadsSummary> getAllLeadsSummary() {
        return leadsSummaryRepository.findAll()
                .stream()
                .sorted((a, b) -> a.getId().compareTo(b.getId()))
                .toList();
    }

    public void deleteLeadsSummaries(List<Long> ids) {
        leadsSummaryRepository.deleteAllById(ids);
    }
}
