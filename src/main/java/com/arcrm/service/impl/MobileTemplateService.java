package com.arcrm.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcrm.model.MobileTemplate;
import com.arcrm.repository.MobileTemplateRepository;

/**
 * TemplateService is a service class that provides business logic for managing templates.
 * It interacts with the `TemplateRepository` to perform CRUD operations on templates.
 */
@Service
public class MobileTemplateService {
    @Autowired
    private MobileTemplateRepository templateRepository;

    public MobileTemplate getTemplate(Long id) {
        return templateRepository.findById(id)
            .orElse(null);
    }

    @Transactional
    public List<MobileTemplate> getAllTemplates(String pageId) {
        return templateRepository.findByPageId(pageId);
    }

    

    public void addTemplate(MobileTemplate template) {
        template.setDeleteable(true);
        templateRepository.save(template);
    }

    public void editTemplate(Long id, MobileTemplate updatedTemplate) {
        MobileTemplate existingTemplate = templateRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Template not found with id: " + id));
        existingTemplate.setName(updatedTemplate.getName());
        existingTemplate.setWebFields(updatedTemplate.getWebFields());
        existingTemplate.setMobileFields(updatedTemplate.getMobileFields());
        existingTemplate.setUserId(updatedTemplate.getUserId());
        existingTemplate.setPrivateTemplate(updatedTemplate.isPrivateTemplate());
        existingTemplate.setPageId(updatedTemplate.getPageId());
        templateRepository.save(existingTemplate);
    }

    public void deleteTemplate(Long id) {
        if (!templateRepository.existsById(id)) {
            throw new IllegalArgumentException("Template not found with id: " + id);
        }
        MobileTemplate template = templateRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Template not found with id: " + id));
        if (!template.isDeleteable()) {
            throw new IllegalStateException("Template cannot be deleted as isDeleteable is false");
        }
        templateRepository.deleteById(id);
    }
    public boolean templateExists(String name, String pageId) {
        return !templateRepository.findByNameAndPageId(name, pageId).isEmpty();
    }
}