package com.arcrm.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.arcrm.model.Webhook;

public interface WebhookRepository extends JpaRepository<Webhook, Long> {
    // Additional query methods can be defined here if needed
    List<Webhook> findByLeadSource(String leadSource);
}
