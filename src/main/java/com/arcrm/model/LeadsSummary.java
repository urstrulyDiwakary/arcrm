package com.arcrm.model;

import jakarta.annotation.Generated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "leads_summary")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LeadsSummary {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "summary_id")
    private String summaryId;

    @Column(name = "summary_name")
    private String summaryName;

    @Column(name = "template_id")
    private Long templateId;

    @Column(name = "summary_template_name")
    private String summaryTemplateName;

    @Column(name = "summary_template_bg_color")
    private String summaryTemplateBgColor;

    @Column(name = "summary_by")
    private String summaryBy;
}
