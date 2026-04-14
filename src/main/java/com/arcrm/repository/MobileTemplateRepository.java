package com.arcrm.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.arcrm.model.MobileTemplate;

public interface MobileTemplateRepository extends JpaRepository<MobileTemplate, Long> {

    List<MobileTemplate> findByPageId(String pageId);

    // @Query("SELECT t FROM MobileTemplate t WHERE t.name = :name AND t.pageId = :pageId")
    List<MobileTemplate> findByNameAndPageId(String name, String pageId);
}
