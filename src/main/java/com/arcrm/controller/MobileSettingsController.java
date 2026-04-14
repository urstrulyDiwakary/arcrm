package com.arcrm.controller;

import com.arcrm.model.MobileSettings;
import com.arcrm.repository.MobileSettingsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class MobileSettingsController {

    @Autowired
    private MobileSettingsRepository repository;

    @GetMapping(value = "/mobilesettings", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<List<MobileSettings>> getAllSettings() {
        try {
            List<MobileSettings> settings = repository.findAll((Sort.by(Sort.Direction.DESC, "id")));
            return ResponseEntity.ok(settings);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    @PostMapping(value = "/mobile-settings", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<MobileSettings> saveSettings(@RequestBody MobileSettings mobileSettings) {
        try {
            MobileSettings savedSettings = repository.save(mobileSettings);
            System.out.println("Received: ");
            return ResponseEntity.ok(savedSettings);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }


    @PutMapping(value = "/mobilesettings/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<MobileSettings> updateSettings(@PathVariable Long id, @RequestBody MobileSettings updatedSettings) {
        try {
            Optional<MobileSettings> existingSettings = repository.findById(id);
            if (!existingSettings.isPresent()) {
                return ResponseEntity.notFound().build();
            }

            MobileSettings settings = existingSettings.get();
            // Update fields
            settings.setCallTracking(updatedSettings.getCallTracking());
            settings.setCallRecording(updatedSettings.getCallRecording());
            settings.setLeadCapture(updatedSettings.getLeadCapture());
            settings.setErrorLog(updatedSettings.getErrorLog());
            settings.setImeiRestriction(updatedSettings.getImeiRestriction());
            // Add other fields if needed

            MobileSettings savedSettings = repository.save(settings);
            return ResponseEntity.ok(savedSettings);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}