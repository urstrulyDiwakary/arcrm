package com.arcrm.service;

import com.arcrm.model.SenderEmailConfig;
import com.arcrm.repository.SenderEmailConfigRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class SenderEmailConfigService {

    @Autowired
    private SenderEmailConfigRepository senderEmailConfigRepository;

    @Transactional
    public SenderEmailConfig saveSenderEmailConfig(SenderEmailConfig config) {
        // If this config is set as default, ensure all others are unset
        if (config.isDefaultSender()) {
            senderEmailConfigRepository.findByDefaultSenderTrue().ifPresent(defaultConfig -> {
                if (!defaultConfig.getId().equals(config.getId())) { // Only unset if it's a different config
                    defaultConfig.setDefaultSender(false);
                    senderEmailConfigRepository.save(defaultConfig);
                }
            });
        }
        return senderEmailConfigRepository.save(config);
    }

    @Transactional
    public SenderEmailConfig updateSenderEmailConfig(Long id, SenderEmailConfig configDetails) {
        SenderEmailConfig config = senderEmailConfigRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("SenderEmailConfig not found with id " + id));

        config.setEmailAddress(configDetails.getEmailAddress());
        config.setHost(configDetails.getHost());
        config.setPort(configDetails.getPort());
        config.setUsername(configDetails.getUsername());
        config.setPassword(configDetails.getPassword()); // In a real app, handle password securely

        // Handle defaultSender flag, ensuring only one is true
        if (configDetails.isDefaultSender() && !config.isDefaultSender()) {
            // New config is being set as default
            senderEmailConfigRepository.findByDefaultSenderTrue().ifPresent(defaultConfig -> {
                defaultConfig.setDefaultSender(false);
                senderEmailConfigRepository.save(defaultConfig);
            });
            config.setDefaultSender(true);
        } else if (!configDetails.isDefaultSender() && config.isDefaultSender()) {
            // Default status is being unset for this config, consider logic if no default is desired
            config.setDefaultSender(false);
        } else {
            // Maintain current default status if not explicitly changed
            config.setDefaultSender(configDetails.isDefaultSender());
        }

        return senderEmailConfigRepository.save(config);
    }

    public Optional<SenderEmailConfig> getSenderEmailConfigById(Long id) {
        return senderEmailConfigRepository.findById(id);
    }

    public List<SenderEmailConfig> getAllSenderEmailConfigs() {
        return senderEmailConfigRepository.findAll();
    }

    public void deleteSenderEmailConfig(Long id) {
        senderEmailConfigRepository.deleteById(id);
    }

    public Optional<SenderEmailConfig> findDefaultSenderConfig() {
        return senderEmailConfigRepository.findByDefaultSenderTrue();
    }

    @Transactional
    public SenderEmailConfig setEmailConfigAsDefault(Long id) {
        SenderEmailConfig configToSetDefault = senderEmailConfigRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("SenderEmailConfig not found with id " + id));

        // Unset current default
        senderEmailConfigRepository.findByDefaultSenderTrue().ifPresent(currentDefault -> {
            if (!currentDefault.getId().equals(id)) { // Only unset if it's a different config
                currentDefault.setDefaultSender(false);
                senderEmailConfigRepository.save(currentDefault);
            }
        });

        // Set the new one as default
        configToSetDefault.setDefaultSender(true);
        return senderEmailConfigRepository.save(configToSetDefault);
    }
}