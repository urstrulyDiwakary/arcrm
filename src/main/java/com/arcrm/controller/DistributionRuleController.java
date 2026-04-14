package com.arcrm.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcrm.model.DistributionRule;
import com.arcrm.service.impl.DistributionRuleService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/distribution-rules")
public class DistributionRuleController {
    @Autowired
    private DistributionRuleService distributionRuleService;

    @PostMapping
    public void createDistributionRule(@RequestBody DistributionRule distributionRule) {
        distributionRuleService.createDistributionRule(distributionRule);
    }

    @PutMapping("/{id}")
    public void updateDistributionRule(@PathVariable Long id, @RequestBody DistributionRule distributionRule) {
        distributionRuleService.updateDistributionRule(id, distributionRule);
    }

    @DeleteMapping("/{id}")
    public void deleteDistributionRule(@PathVariable Long id) {
        distributionRuleService.deleteDistributionRule(id);
    }

    @GetMapping("/{id}")
    public DistributionRule getDistributionRule(@PathVariable Long id) {
        return distributionRuleService.getDistributionRule(id);
    }

    @GetMapping
    public List<DistributionRule> getAllDistributionRules() {
        return distributionRuleService.getAllDistributionRules();
    }

}
