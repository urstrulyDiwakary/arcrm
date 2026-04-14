package com.arcrm.repository;

import com.arcrm.model.MobileSettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MobileSettingsRepository extends JpaRepository<MobileSettings, Long> {
}