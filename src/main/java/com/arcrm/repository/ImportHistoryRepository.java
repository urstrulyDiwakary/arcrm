package com.arcrm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;

import com.arcrm.model.LeadImportHistory;

public interface ImportHistoryRepository extends JpaRepository<LeadImportHistory, Long>, PagingAndSortingRepository<LeadImportHistory, Long>, JpaSpecificationExecutor<LeadImportHistory> {

}
