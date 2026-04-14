package com.arcrm.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.arcrm.model.Template;

public interface TemplateRepository extends JpaRepository<Template, Long> {

    List<Template> findByPageId(String pageId);
    
}
