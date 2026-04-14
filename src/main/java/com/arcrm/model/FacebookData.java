package com.arcrm.model;

import jakarta.annotation.Generated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor 
@Entity
@Table(name = "facebook_data")
public class FacebookData {

    @Id
    private String id;
    private String username;
    @Column(name = "access_token", columnDefinition = "TEXT")
    private String accessToken;
    @Column(name = "page_access_token", columnDefinition = "TEXT")
    private String pageAccessToken;
    private String formId;
    private String mapperName;
    @Column(name = "mappings", columnDefinition = "TEXT")
    private String mappings;
}
