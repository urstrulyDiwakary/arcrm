package com.arcrm.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arcrm.model.GlobalSettings;
import com.arcrm.service.impl.GlobalSettingsService;

@RestController
@RequestMapping("/api/global-settings")
public class GlobalSettingsController {
    @Autowired
    private GlobalSettingsService globalSettingsService;

    @GetMapping("/")
    public ResponseEntity<List<GlobalSettings>> getAllSettings() {
        try {
            List<GlobalSettings> settings = globalSettingsService.getAllSettings();
            return ResponseEntity.ok(settings);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @PostMapping("/")
    public ResponseEntity<GlobalSettings> saveSetting(@RequestBody GlobalSettings setting) {
        try {
            GlobalSettings savedSetting = globalSettingsService.saveSetting(setting);
            return ResponseEntity.ok(savedSetting);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @PutMapping("/{key}")
    public ResponseEntity<GlobalSettings> updateSetting(@PathVariable String key, @RequestBody GlobalSettings setting) {
        try {
            GlobalSettings existingSetting = globalSettingsService.getSettingByKey(key);
            if (existingSetting == null) {
                return ResponseEntity.notFound().build();
            }
            existingSetting.setIsActive(setting.getIsActive());
            globalSettingsService.updateSetting(existingSetting);
            return ResponseEntity.ok(existingSetting);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/{key}")
    public ResponseEntity<GlobalSettings> getSettingByKey(@PathVariable String key) {
        try {
            GlobalSettings setting = globalSettingsService.getSettingByKey(key);
            if (setting == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(setting);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
