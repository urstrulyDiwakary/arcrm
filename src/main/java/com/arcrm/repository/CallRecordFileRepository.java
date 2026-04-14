package com.arcrm.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.arcrm.model.CallRecordFile;

@Repository
public interface CallRecordFileRepository extends JpaRepository<CallRecordFile, Long> {
    // Custom query methods can be defined here if needed
    List<CallRecordFile> findByCallRecordDataEntityIdIn(List<UUID> callRecordDataEntityIds);
}
