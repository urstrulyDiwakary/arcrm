package com.arcrm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.arcrm.model.DistributionRule;

@Repository
public interface DistributionRuleRepository extends JpaRepository<DistributionRule, Long> {
    
    // Custom query methods can be defined here if needed
    // For example, to find rules by a specific attribute:
    // List<DistributionRule> findByAttribute(String attribute);
    
    // You can also define methods for pagination and sorting if required
    
}
