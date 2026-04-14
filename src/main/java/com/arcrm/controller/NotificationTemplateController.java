// src/main/java/com/example/notificationtemplateapp/controller/NotificationTemplateController.java
package com.arcrm.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.arcrm.model.NotificationTemplate;
import com.arcrm.service.impl.NotificationTemplateService;

import java.util.List;

/**
 * REST Controller for managing NotificationTemplate entities.
 * Exposes API endpoints for CRUD operations.
 */
@RestController
@RequestMapping("/api/templates") // Base path for all endpoints in this controller
public class NotificationTemplateController {

    @Autowired
    private NotificationTemplateService templateService;

    /**
     * GET /api/templates
     * Retrieves all notification templates.
     * @return A list of NotificationTemplate objects.
     */
    @GetMapping
    public List<NotificationTemplate> getAllTemplates() {
        return templateService.getAllTemplates();
    }

    /**
     * GET /api/templates/{id}
     * Retrieves a single notification template by ID.
     * @param id The ID of the template.
     * @return ResponseEntity with the NotificationTemplate if found, or 404 Not Found.
     */
    @GetMapping("/{id}")
    public ResponseEntity<NotificationTemplate> getTemplateById(@PathVariable Long id) {
        return templateService.getTemplateById(id)
                .map(ResponseEntity::ok) // If found, return 200 OK with the template
                .orElse(ResponseEntity.notFound().build()); // If not found, return 404 Not Found
    }

    /**
     * POST /api/templates
     * Creates a new notification template.
     * @param template The NotificationTemplate object to create (sent in request body).
     * @return ResponseEntity with the created NotificationTemplate and 201 Created status.
     */
    @PostMapping
    public ResponseEntity<NotificationTemplate> createTemplate(@RequestBody NotificationTemplate template) {
        NotificationTemplate createdTemplate = templateService.createTemplate(template);
        return new ResponseEntity<>(createdTemplate, HttpStatus.CREATED); // Return 201 Created
    }

    /**
     * PUT /api/templates/{id}
     * Updates an existing notification template.
     * @param id The ID of the template to update.
     * @param template The updated NotificationTemplate object (sent in request body).
     * @return ResponseEntity with the updated NotificationTemplate if found, or 404 Not Found.
     */
    @PutMapping("/{id}")
    public ResponseEntity<NotificationTemplate> updateTemplate(@PathVariable Long id, @RequestBody NotificationTemplate template) {
        return templateService.updateTemplate(id, template)
                .map(ResponseEntity::ok) // If updated, return 200 OK with the updated template
                .orElse(ResponseEntity.notFound().build()); // If not found, return 404 Not Found
    }

    /**
     * DELETE /api/templates/{id}
     * Deletes a notification template by ID.
     * @param id The ID of the template to delete.
     * @return ResponseEntity with 204 No Content if deleted, or 404 Not Found.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTemplate(@PathVariable Long id) {
        if (templateService.deleteTemplate(id)) {
            return ResponseEntity.noContent().build(); // Return 204 No Content on successful deletion
        } else {
            return ResponseEntity.notFound().build(); // Return 404 Not Found if template doesn't exist
        }
    }
}
