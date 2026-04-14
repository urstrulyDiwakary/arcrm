package com.arcrm.model;

import java.time.LocalDateTime;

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
@Table(name = "facebook_lead_log")
public class FacebookLeadLog {

    @Id
    @Column
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long id;
    
    private String accountInfo;
    private String leadId;
    @Column(columnDefinition = "TEXT")
    private String leadData;
    private String leadStatus;
    private LocalDateTime leadCreatedTime;
    private LocalDateTime leadUpdatedTime;
    private String failedReason;
}
