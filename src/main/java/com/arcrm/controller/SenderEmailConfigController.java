package com.arcrm.controller;

import com.arcrm.model.SenderEmailConfig;
import com.arcrm.service.SenderEmailConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sender-configs")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8000"}) // Adjust origins as needed
public class SenderEmailConfigController {

    @Autowired
    private SenderEmailConfigService senderEmailConfigService;

    @PostMapping
    public ResponseEntity<SenderEmailConfig> createSenderEmailConfig(@RequestBody SenderEmailConfig config) {
        SenderEmailConfig savedConfig = senderEmailConfigService.saveSenderEmailConfig(config);
        return new ResponseEntity<>(savedConfig, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<SenderEmailConfig>> getAllSenderEmailConfigs() {
        List<SenderEmailConfig> configs = senderEmailConfigService.getAllSenderEmailConfigs();
        return new ResponseEntity<>(configs, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SenderEmailConfig> getSenderEmailConfigById(@PathVariable Long id) {
        return senderEmailConfigService.getSenderEmailConfigById(id)
                .map(config -> new ResponseEntity<>(config, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SenderEmailConfig> updateSenderEmailConfig(@PathVariable Long id, @RequestBody SenderEmailConfig configDetails) {
        try {
            SenderEmailConfig updatedConfig = senderEmailConfigService.updateSenderEmailConfig(id, configDetails);
            return new ResponseEntity<>(updatedConfig, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSenderEmailConfig(@PathVariable Long id) {
        senderEmailConfigService.deleteSenderEmailConfig(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PutMapping("/{id}/set-default")
    public ResponseEntity<SenderEmailConfig> setDefaultSenderEmailConfig(@PathVariable Long id) {
        try {
            SenderEmailConfig updatedConfig = senderEmailConfigService.setEmailConfigAsDefault(id);
            return new ResponseEntity<>(updatedConfig, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}