package com.arcrm.repository;

import com.arcrm.model.SenderEmailConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SenderEmailConfigRepository extends JpaRepository<SenderEmailConfig, Long> {
    Optional<SenderEmailConfig> findByEmailAddress(String emailAddress);
    Optional<SenderEmailConfig> findByDefaultSenderTrue();
}