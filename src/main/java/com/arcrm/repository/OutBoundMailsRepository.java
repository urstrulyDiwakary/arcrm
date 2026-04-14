package com.arcrm.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;

import com.arcrm.model.OutBoundMails;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface OutBoundMailsRepository extends JpaRepository<OutBoundMails, Long> {

    @Modifying
    @Transactional
    void deleteByReasonAndModuleId(String name, String id);
}
