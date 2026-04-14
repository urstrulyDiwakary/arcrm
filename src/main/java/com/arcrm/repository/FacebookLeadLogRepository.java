package com.arcrm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;

import com.arcrm.model.FacebookLeadLog;

public interface FacebookLeadLogRepository extends PagingAndSortingRepository<FacebookLeadLog, Long>, JpaSpecificationExecutor<FacebookLeadLog>, JpaRepository<FacebookLeadLog, Long> {
    // Custom query methods can be defined here if needed
    
}
