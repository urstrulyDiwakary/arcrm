package com.arcrm.controller;

import com.arcrm.model.Template;
import com.arcrm.service.impl.TemplateService;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

/**
 * TemplateController is a REST controller that provides endpoints for managing templates.
 * It supports operations such as retrieving a single template, fetching all templates,
 * adding a new template, editing an existing template, and deleting a template.
 *
 * This controller interacts with the `TemplateService` to perform the required operations.
 *
 * Annotations:
 * - `@RestController`: Marks this class as a REST controller.
 * - `@RequestMapping("/api/template")`: Maps all endpoints in this controller to the `/api/template` base URL.
 * - `@CrossOrigin(origins = "*", allowedHeaders = "*")`: Allows cross-origin requests from any origin.
 *
 * Dependencies:
 * - `TemplateService`: Service layer for business logic related to templates.
 */
@RestController
@RequestMapping("/api/template")
@Slf4j
public class TemplateController {

    @Autowired
    private TemplateService templateService;

    /**
 * Retrieves a template by its ID.
 *
 * Endpoint: `GET /api/template/{id}`
 *
 * Path Variables:
 * - `id` (required): The ID of the template to retrieve.
 *
 * Logic:
 * - Fetches the template with the specified ID using the `TemplateService.getTemplate` method.
 * - If the template exists, returns it in the response.
 * - If the template does not exist, returns a `404 Not Found` response.
 *
 * Returns:
 * - `200 OK`: The template object.
 * - `404 Not Found`: If the template with the specified ID does not exist.
 *
 * Example Request:
 * ```
 * GET /api/template/1
 * ```
 */
    @GetMapping("/{id}")
    public ResponseEntity<Template> getTemplate(@PathVariable Long id) {
        Template template = templateService.getTemplate(id);
        if (template != null) {
            return ResponseEntity.ok(template);
        } else {
            return ResponseEntity.status(404).body(null);
        }
    }

    /**
 * Retrieves all templates.
 *
 * Endpoint: `GET /api/template/all`
 *
 * Logic:
 * - Fetches all templates using the `TemplateService.getAllTemplates` method.
 * - Wraps the list of templates in a response map with the key `"templates"`.
 *
 * Returns:
 * - `200 OK`: A map containing the list of all templates.
 *
 * Example Request:
 * ```
 * GET /api/template/all
 * ```
 *
 * Example Response:
 * ```
 * {
 *   "templates": [
 *     { "templateId": 1, "name": "Template 1", ... },
 *     { "templateId": 2, "name": "Template 2", ... }
 *   ]
 * }
 * ```
 */
    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllTemplates(@RequestParam String pageId) {
        Map<String, Object> response = new HashMap<>();
        response.put("templates", templateService.getAllTemplates(pageId));
        return ResponseEntity.ok(response);
    }

/**
 * Adds a new template.
 *
 * Endpoint: `POST /api/template/add`
 *
 * Request Body:
 * - `Template` (required): The template object to be added.
 *
 * Logic:
 * - Delegates the request to the `TemplateService.addTemplate` method to save the new template.
 * - Sets the `isDeleteable` property of the template to `true` before saving.
 *
 * Returns:
 * - `200 OK`: A success message indicating that the template was added successfully.
 *
 * Example Request:
 * ```
 * POST /api/template/add
 * {
 *   "name": "New Template",
 *   "webFields": "field1,field2",
 *   "mobileFields": "field3,field4",
 *   "userId": "user123",
 *   "privateTemplate": false
 * }
 * ```
 *
 * Example Response:
 * ```
 * Template added successfully
 * ```
 */
    @PostMapping("/add")
    public ResponseEntity<String> addTemplate(@RequestBody Template template) {
        templateService.addTemplate(template);
        return ResponseEntity.ok("Template added successfully");
    }

    /**
 * Edits an existing template by its ID.
 *
 * Endpoint: `POST /api/template/edit/{id}`
 *
 * Path Variables:
 * - `id` (required): The ID of the template to edit.
 *
 * Request Body:
 * - `Template` (required): The updated template object.
 *
 * Logic:
 * - Checks if the template with the specified ID exists using the `TemplateService.getTemplate` method.
 * - If the template exists, updates its fields and saves the changes using the `TemplateService.editTemplate` method.
 * - If the template does not exist, returns a `404 Not Found` response.
 *
 * Returns:
 * - `200 OK`: A success message indicating that the template was updated successfully.
 * - `404 Not Found`: If the template with the specified ID does not exist.
 *
 * Example Request:
 * ```
 * POST /api/template/edit/1
 * {
 *   "name": "Updated Template",
 *   "webFields": "field1,field2",
 *   "mobileFields": "field3,field4",
 *   "userId": "user123",
 *   "privateTemplate": true
 * }
 * ```
 *
 * Example Response:
 * ```
 * Template updated successfully
 * ```
 */
    @PostMapping("/edit/{id}")
    public ResponseEntity<String> editTemplate(@PathVariable Long id, @RequestBody Template template) {
        if (templateService.getTemplate(id) != null) {
            template.setTemplateId(id);
            templateService.editTemplate(id, template);
            return ResponseEntity.ok("Template updated successfully");
        } else {
            return ResponseEntity.status(404).body("Template not found");
        }
    }

    /**
 * Deletes a template by its ID.
 *
 * Endpoint: `DELETE /api/template/delete/{id}`
 *
 * Path Variables:
 * - `id` (required): The ID of the template to delete.
 *
 * Logic:
 * - Checks if the template with the specified ID exists using the `TemplateService.getTemplate` method.
 * - If the template exists and is deletable (`isDeleteable` is `true`), deletes it using the `TemplateService.deleteTemplate` method.
 * - If the template does not exist, returns a `404 Not Found` response.
 * - If the template is not deletable, throws an exception.
 *
 * Returns:
 * - `200 OK`: A success message indicating that the template was deleted successfully.
 * - `404 Not Found`: If the template with the specified ID does not exist.
 * - `400 Bad Request`: If the template is not deletable.
 *
 * Example Request:
 * ```
 * DELETE /api/template/delete/1
 * ```
 *
 * Example Response:
 * ```
 * Template deleted successfully
 * ```
 */
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteTemplate(@PathVariable Long id) {
        if (templateService.getTemplate(id) != null) {
            templateService.deleteTemplate(id);
            return ResponseEntity.ok("Template deleted successfully");
        } else {
            return ResponseEntity.status(404).body("Template not found");
        }
    }

}
