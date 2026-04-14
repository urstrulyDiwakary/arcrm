package com.arcrm.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;

import com.arcrm.model.CallRecordDataEntity;

@Repository
public interface CallRecordDataEntityRepository extends JpaRepository<CallRecordDataEntity,UUID>,PagingAndSortingRepository<CallRecordDataEntity, UUID>, JpaSpecificationExecutor<CallRecordDataEntity> {
    
}
