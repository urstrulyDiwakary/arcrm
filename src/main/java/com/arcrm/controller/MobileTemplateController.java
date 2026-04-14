package com.arcrm.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.arcrm.model.MobileTemplate;
import com.arcrm.service.impl.MobileTemplateService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/mobiletemplate")
@Slf4j
public class MobileTemplateController {

    @Autowired
    private MobileTemplateService templateService;

    @GetMapping("/{id}")
    public ResponseEntity<MobileTemplate> getTemplate(@PathVariable Long id) {
        MobileTemplate template = templateService.getTemplate(id);
        return template != null ? ResponseEntity.ok(template) : ResponseEntity.status(404).body(null);
    }

    @GetMapping("/all")
    public ResponseEntity<Map<String, Object>> getAllTemplates(@RequestParam String pageId) {
        Map<String, Object> response = new HashMap<>();
        response.put("templates", templateService.getAllTemplates(pageId));
        return ResponseEntity.ok(response);
    }

    @PostMapping("/add")
    public ResponseEntity<Map<String, String>> addTemplate(@RequestBody MobileTemplate template) {
        if (templateService.templateExists(template.getName(), template.getPageId())) {
            return ResponseEntity.status(409).body(Map.of("error", "A template with this name already exists for the given page"));
        }

        template.setIsMobile(template.getMobileFields() != null && !template.getMobileFields().isEmpty());
        templateService.addTemplate(template);

        return ResponseEntity.ok(Map.of("message", "Template added successfully"));
    }

    @PostMapping("/edit/{id}")
    public ResponseEntity<Map<String, String>> editTemplate(@PathVariable Long id, @RequestBody MobileTemplate template) {
        if (templateService.getTemplate(id) != null) {
            template.setTemplateId(id);
            templateService.editTemplate(id, template);
            return ResponseEntity.ok(Map.of("message", "Template updated successfully"));
        } else {
            return ResponseEntity.status(404).body(Map.of("error", "Template not found"));
        }
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Map<String, String>> deleteTemplate(@PathVariable Long id) {
        try {
            templateService.deleteTemplate(id);
            return ResponseEntity.ok(Map.of("message", "Template deleted successfully"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(Map.of("error", "Template not found"));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(400).body(Map.of("error", "Template cannot be deleted as it is not deleteable"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, String>> updateTemplate(@PathVariable Long id, @RequestBody MobileTemplate template) {
        try {
            MobileTemplate existingTemplate = templateService.getTemplate(id);
            if (existingTemplate == null) {
                return ResponseEntity.status(404).body(Map.of("error", "Template not found"));
            }

            if (!existingTemplate.getName().equals(template.getName())
                && templateService.templateExists(template.getName(), template.getPageId())) {
                return ResponseEntity.status(409).body(Map.of("error", "A template with this name already exists for the given page"));
            }

            template.setTemplateId(id);
            templateService.editTemplate(id, template);
            return ResponseEntity.ok(Map.of("message", "Template updated successfully"));

        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to update template"));
        }
    }
}
