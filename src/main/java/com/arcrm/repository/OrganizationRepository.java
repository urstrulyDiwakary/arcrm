package com.arcrm.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.arcrm.model.Organization;

public interface OrganizationRepository extends JpaRepository<Organization, Long> {
}