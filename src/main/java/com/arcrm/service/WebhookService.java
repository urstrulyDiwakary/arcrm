package com.arcrm.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arcrm.model.Webhook;
import com.arcrm.repository.WebhookRepository;

@Service
public class WebhookService {
    @Autowired
    private WebhookRepository webhookRepository;

    public Webhook createWebhook(Webhook webhook) {
        return webhookRepository.save(webhook);
    }

    public Webhook updateWebhook(Long id, Webhook updatedWebhook) {
        Webhook existingWebhook = webhookRepository.findById(id).orElseThrow(() -> new RuntimeException("Webhook not found"));
        existingWebhook.setName(updatedWebhook.getName());
        return webhookRepository.save(existingWebhook);
    }

    public void deleteWebhook(Long id) {
        webhookRepository.deleteById(id);
    }

    public List<Webhook> getAllWebhooks(String leadSource) {
        if(leadSource!=null && !leadSource.isEmpty()){
            return webhookRepository.findByLeadSource(leadSource);
        }
        return webhookRepository.findAll();
    }

    public Webhook getWebhookById(Long id) {
        return webhookRepository.findById(id).orElseThrow(() -> new RuntimeException("Webhook not found"));
    }

}
