package com.arcrm.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcrm.model.NotificationTemplate;
import com.arcrm.repository.NotificationTemplateRepository;

import java.util.List;
import java.util.Optional;

/**
 * Service class for managing NotificationTemplate entities.
 * Provides methods for CRUD operations.
 */
@Service
public class NotificationTemplateService {

    @Autowired
    private NotificationTemplateRepository templateRepository;

    /**
     * Retrieves all notification templates.
     * @return A list of all NotificationTemplate objects.
     */
    public List<NotificationTemplate> getAllTemplates() {
        return templateRepository.findAll();
    }

    /**
     * Retrieves a notification template by its ID.
     * @param id The ID of the template to retrieve.
     * @return An Optional containing the NotificationTemplate if found, otherwise empty.
     */
    public Optional<NotificationTemplate> getTemplateById(Long id) {
        return templateRepository.findById(id);
    }

    /**
     * Creates a new notification template.
     * @param template The NotificationTemplate object to save.
     * @return The saved NotificationTemplate object.
     */
    public NotificationTemplate createTemplate(NotificationTemplate template) {
        return templateRepository.save(template);
    }

    /**
     * Updates an existing notification template.
     * @param id The ID of the template to update.
     * @param updatedTemplate The NotificationTemplate object with updated details.
     * @return An Optional containing the updated NotificationTemplate if found and updated, otherwise empty.
     */
    @Transactional
    public Optional<NotificationTemplate> updateTemplate(Long id, NotificationTemplate updatedTemplate) {
        return templateRepository.findById(id).map(existingTemplate -> {
            existingTemplate.setName(updatedTemplate.getName());
            existingTemplate.setType(updatedTemplate.getType());
            existingTemplate.setTemplateContent(updatedTemplate.getTemplateContent());
            existingTemplate.setSubject(updatedTemplate.getSubject());
            existingTemplate.setSenderEmail(updatedTemplate.getSenderEmail());
            existingTemplate.setToMail(updatedTemplate.getToMail());
            existingTemplate.setCc(updatedTemplate.getCc());
            existingTemplate.setBcc(updatedTemplate.getBcc());
            existingTemplate.setActive(updatedTemplate.isActive());
            existingTemplate.setSenderEmailConfig(updatedTemplate.getSenderEmailConfig());

            return templateRepository.save(existingTemplate);
        });
    }

    /**
     * Deletes a notification template by its ID.
     * @param id The ID of the template to delete.
     * @return true if the template was found and deleted, false otherwise.
     */
    public boolean deleteTemplate(Long id) {
        if (templateRepository.existsById(id)) {
            templateRepository.deleteById(id);
            return true;
        }
        return false;
    }
}
