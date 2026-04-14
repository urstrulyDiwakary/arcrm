package com.arcrm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;

import com.arcrm.model.WebhookLogs;

public interface WebhookLogsRepository extends PagingAndSortingRepository<WebhookLogs, Long>, JpaSpecificationExecutor<WebhookLogs>, JpaRepository<WebhookLogs, Long> {
    // Additional query methods can be defined here if needed
    
}
