package com.arcrm.model;

import jakarta.persistence.*;

@Entity
@Table(name = "mobile_template")
public class MobileTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "template_id")
    private Long templateId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "is_mobile", nullable = false)
    private Boolean isMobile;

    @Column(name = "web_fields")
    private String webFields;

    @Column(name = "mobile_fields")
    private String mobileFields;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    @Column(name = "private_template", nullable = false)
    private boolean privateTemplate;

    @Column(name = "is_deleteable", nullable = false)
    private boolean isDeleteable = true;  // default true (optional)

    @Column(name = "page_id", nullable = false)
    private String pageId;

    @Lob
    @Column(name = "searchcriteria_list", columnDefinition = "TEXT")
    private String searchCriteriaList;

    // --- Getters and setters ---

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Boolean getIsMobile() {
        return isMobile;
    }

    public void setIsMobile(Boolean isMobile) {
        this.isMobile = isMobile;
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

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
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
