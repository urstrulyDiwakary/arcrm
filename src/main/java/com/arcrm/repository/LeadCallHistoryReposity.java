package com.arcrm.repository;

import com.arcrm.model.LeadCallHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LeadCallHistoryReposity extends JpaRepository<LeadCallHistory, Long> {
}
