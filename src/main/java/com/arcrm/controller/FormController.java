package com.arcrm.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.arcrm.model.Form;
import com.arcrm.service.impl.FormService;

import lombok.extern.slf4j.Slf4j;

import java.util.List;

@RestController
@RequestMapping("/api/forms")
@Slf4j
public class FormController {

    @Autowired
    private FormService formService;

    @GetMapping
    public List<Form> getAllForms() {
        return formService.getAllForms();
    }

    @GetMapping("/{name}")
    public ResponseEntity<Form> getFormByName(@PathVariable String name) {
        return formService.getFormByName(name)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{name}")
    public ResponseEntity<Form> updateFormByName(@PathVariable String name, @RequestBody Form form) {
        return formService.getFormByName(name)
                .map(existingForm -> {
                    log.info(existingForm.toString());
                    existingForm.setGroups(form.getGroups());
                    return ResponseEntity.ok(formService.saveForm(existingForm));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{name}")
    public ResponseEntity<Object> deleteFormByName(@PathVariable String name) {
        return formService.getFormByName(name)
                .map(existingForm -> {
                    formService.deleteForm(existingForm.getName());
                    return ResponseEntity.noContent().build();
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Form createForm(@RequestBody Form form) {
        return formService.saveForm(form);
    }

}
