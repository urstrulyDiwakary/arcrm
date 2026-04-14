package com.arcrm.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.arcrm.model.FacebookData;

public interface FacebookDataRepository extends JpaRepository<FacebookData, String> {
    
    
}
