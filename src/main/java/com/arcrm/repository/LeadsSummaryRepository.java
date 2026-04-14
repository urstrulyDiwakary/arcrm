package com.arcrm.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.arcrm.model.LeadsSummary;

public interface LeadsSummaryRepository extends JpaRepository<LeadsSummary, Long> {

    List<LeadsSummary> findBySummaryId(String id);
    // Custom query methods can be defined here if needed
    // For example, to find leads by a specific criteria
    // List<LeadHistory> findBySomeCriteria(String criteria);
    
}
