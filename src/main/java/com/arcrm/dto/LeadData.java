package com.arcrm.dto;

import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public class LeadData {
        private String id;
        private LocalDateTime created_time;
        private List<FieldData> field_data;

        // Getters and Setters
    

    @Data
    @NoArgsConstructor 
    @AllArgsConstructor
    public static class FieldData {
        private String name;
        private List<String> values;

        // Getters and Setters
    }
}
