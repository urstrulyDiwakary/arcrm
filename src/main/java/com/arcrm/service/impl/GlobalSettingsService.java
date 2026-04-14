package com.arcrm.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.arcrm.model.GlobalSettings;
import com.arcrm.repository.GlobalSettingsRepository;

@Service
public class GlobalSettingsService {
    
    @Autowired
    private GlobalSettingsRepository globalSettingsRepository;

    public List<GlobalSettings> getAllSettings() {
        return globalSettingsRepository.findAll();
    }

    public GlobalSettings getSettingByKey(String key) {
        return globalSettingsRepository.findById(key).orElse(null);
    }

    public GlobalSettings saveSetting(GlobalSettings setting) {
        return globalSettingsRepository.save(setting);
    }

    public void updateSetting(GlobalSettings setting) {
        globalSettingsRepository.save(setting);
    }
}
