package com.arcrm.dto;

public class TemplateFields {
    private String fieldName;
    private String fieldId;
    private String sortOrder;

    public String getFieldName() {
        return fieldName;
    }
    public void setFieldName(String fieldName) {
        this.fieldName = fieldName;
    }
    public String getSortOrder() {
        return sortOrder;
    }
    public void setSortOrder(String sortOrder) {
        this.sortOrder = sortOrder;
    }

    public void setFieldId(String fieldId) {
        this.fieldId = fieldId;
    }
    
    public String getFieldId() {
        return fieldId;
    }
    
}
