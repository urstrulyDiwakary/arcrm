package com.arcrm.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.arcrm.model.Organization;
import com.arcrm.repository.OrganizationRepository;

@RestController
@RequestMapping("/api/organization")
public class OrganizationController {

    @Autowired
    private OrganizationRepository repository;

    @PostMapping
    public Organization save(@RequestBody Organization organization) {
        return repository.save(organization);
    }

    @GetMapping("/{id}")
    public Organization getById(@PathVariable Long id) {
        return repository.findById(id).orElse(null);
    }
}
