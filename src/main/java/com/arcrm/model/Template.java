package com.arcrm.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

@Entity
@Table(name = "template")
public class Template {
    @Id
    @Column(name = "template_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long templateId;

    @Column(name = "name")
    private String name;

    @Column(name = "web_fields")
    private String webFields;

    @Column(name = "mobile_fields")
    private String mobileFields;

    @Column(name = "user_id")
    private String userId;

    @Column(name = "private_template")
    private boolean privateTemplate;

    @Column(name = "is_deleteable")
    private boolean isDeleteable;

    @Column(name = "page_id")
    private String pageId;

    @Column(name = "searchcriteria_list", columnDefinition = "TEXT")
    private String searchCriteriaList;

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public String getWebFields() {
        return webFields;
    }

    public void setWebFields(String webFields) {
        this.webFields = webFields;
    }

    public String getMobileFields() {
        return mobileFields;
    }

    public void setMobileFields(String mobileFields) {
        this.mobileFields = mobileFields;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public boolean isPrivateTemplate() {
        return privateTemplate;
    }

    public void setPrivateTemplate(boolean privateTemplate) {
        this.privateTemplate = privateTemplate;
    }

    public boolean isDeleteable() {
        return isDeleteable;
    }

    public void setDeleteable(boolean isDeleteable) {
        this.isDeleteable = isDeleteable;
    }

    public String getPageId() {
        return pageId;
    }

    public void setPageId(String pageId) {
        this.pageId = pageId;
    }

    public String getSearchCriteriaList() {
        return searchCriteriaList;
    }

    public void setSearchCriteriaList(String searchCriteriaList) {
        this.searchCriteriaList = searchCriteriaList;
    }
}

