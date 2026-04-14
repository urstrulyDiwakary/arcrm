package com.arcrm.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.arcrm.model.Template;
import com.arcrm.repository.TemplateRepository;

/**
 * TemplateService is a service class that provides business logic for managing templates.
 * It interacts with the `TemplateRepository` to perform CRUD operations on templates.
 *
 * Responsibilities:
 * - Retrieve a single template by ID.
 * - Retrieve all templates.
 * - Add a new template.
 * - Edit an existing template.
 * - Delete a template by ID.
 *
 * Annotations:
 * - `@Service`: Marks this class as a Spring service component.
 *
 * Dependencies:
 * - `TemplateRepository`: Repository for accessing template data.
 */
@Service
public class TemplateService {
    @Autowired
    private TemplateRepository templateRepository;

    /**
 * Retrieves a template by its ID.
 *
 * Parameters:
 * - `id` (Long): The ID of the template to retrieve.
 *
 * Logic:
 * - Fetches the template with the specified ID using the `TemplateRepository.findById` method.
 * - Returns the template if it exists, or `null` if it does not.
 *
 * Returns:
 * - `Template`: The template object, or `null` if not found.
 *
 * Example Usage:
 * ```
 * Template template = templateService.getTemplate(1L);
 * ```
 */
    public Template getTemplate(Long id) {
        return templateRepository.findById(id)
            .orElse(null);
    }

    /**
 * Retrieves all templates from the database.
 *
 * Logic:
 * - Fetches all templates using the `TemplateRepository.findAll` method.
 *
 * Returns:
 * - `List<Template>`: A list of all templates.
 *
 * Example Usage:
 * ```
 * List<Template> templates = templateService.getAllTemplates();
 * ```
 */
    @Transactional
    public List<Template> getAllTemplates(String pageId) {
        return templateRepository.findByPageId(pageId);
    }

    /**
 * Adds a new template to the database.
 *
 * Parameters:
 * - `template` (Template): The template object to be added.
 *
 * Logic:
 * - Sets the `isDeleteable` property of the template to `true`.
 * - Saves the template using the `TemplateRepository.save` method.
 *
 * Returns:
 * - `void`
 *
 * Example Usage:
 * ```
 * Template newTemplate = new Template();
 * newTemplate.setName("New Template");
 * templateService.addTemplate(newTemplate);
 * ```
 */
    public void addTemplate(Template template) {
        template.setDeleteable(true);
        templateRepository.save(template);
    }

    /**
 * Updates an existing template by its ID.
 *
 * Parameters:
 * - `id` (Long): The ID of the template to update.
 * - `updatedTemplate` (Template): The updated template object.
 *
 * Logic:
 * - Fetches the existing template using the `TemplateRepository.findById` method.
 * - Throws an exception if the template does not exist.
 * - Updates the fields of the existing template with the values from the updated template.
 * - Saves the updated template using the `TemplateRepository.save` method.
 *
 * Returns:
 * - `void`
 *
 * Example Usage:
 * ```
 * Template updatedTemplate = new Template();
 * updatedTemplate.setName("Updated Template");
 * templateService.editTemplate(1L, updatedTemplate);
 * ```
 */
    public void editTemplate(Long id, Template updatedTemplate) {
        Template existingTemplate = templateRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Template not found with id: " + id));
        existingTemplate.setName(updatedTemplate.getName());
        existingTemplate.setWebFields(updatedTemplate.getWebFields());
        existingTemplate.setMobileFields(updatedTemplate.getMobileFields());
        existingTemplate.setUserId(updatedTemplate.getUserId());
        existingTemplate.setPrivateTemplate(updatedTemplate.isPrivateTemplate());
        if(updatedTemplate.getSearchCriteriaList()!=null){
            existingTemplate.setSearchCriteriaList(updatedTemplate.getSearchCriteriaList());
        }
        templateRepository.save(existingTemplate);
    }

    /**
 * Deletes a template by its ID.
 *
 * Parameters:
 * - `id` (Long): The ID of the template to delete.
 *
 * Logic:
 * - Checks if the template exists using the `TemplateRepository.existsById` method.
 * - Throws an exception if the template does not exist.
 * - Fetches the template using the `TemplateRepository.findById` method.
 * - Throws an exception if the template is not deletable (`isDeleteable` is `false`).
 * - Deletes the template using the `TemplateRepository.deleteById` method.
 *
 * Returns:
 * - `void`
 *
 * Example Usage:
 * ```
 * templateService.deleteTemplate(1L);
 * ```
 */
    public void deleteTemplate(Long id) {
        if (!templateRepository.existsById(id)) {
            throw new IllegalArgumentException("Template not found with id: " + id);
        }
        Template template = templateRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Template not found with id: " + id));
        if (!template.isDeleteable()) {
            throw new IllegalStateException("Template cannot be deleted as isDeleteTable is false");
        }
        templateRepository.deleteById(id);
    }
}
