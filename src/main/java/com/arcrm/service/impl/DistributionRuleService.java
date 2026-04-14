package com.arcrm.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arcrm.model.DistributionRule;
import com.arcrm.repository.DistributionRuleRepository;

@Service
public class DistributionRuleService {
    @Autowired
    private DistributionRuleRepository distributionRuleRepository;

    public DistributionRule createDistributionRule(DistributionRule distributionRule) {
        return distributionRuleRepository.save(distributionRule);
    }

    public DistributionRule updateDistributionRule(Long id, DistributionRule updatedRule) {
        return distributionRuleRepository.findById(id).map(rule -> {
            if (updatedRule.getName() != null && !updatedRule.getName().equals(rule.getName())) {
                rule.setName(updatedRule.getName());
            }
            if(updatedRule.getTemplate() != null) {
                rule.setTemplate(updatedRule.getTemplate());
            }
            if(updatedRule.getUsers() != null && !updatedRule.getUsers().equals(rule.getUsers())) {
                rule.setUsers(updatedRule.getUsers());
            }
            return distributionRuleRepository.save(rule);
        }).orElseThrow(() -> new RuntimeException("DistributionRule not found"));
    }

    public void deleteDistributionRule(Long id) {
        distributionRuleRepository.deleteById(id);
    }

    public DistributionRule getDistributionRule(Long id) {
        return distributionRuleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("DistributionRule not found"));
    }

    public List<DistributionRule> getAllDistributionRules() {
        return distributionRuleRepository.findAll();
    }
}
