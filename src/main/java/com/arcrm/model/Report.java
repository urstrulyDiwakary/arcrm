package com.arcrm.model;

import java.time.LocalDate;
import java.util.Map;

import org.hibernate.annotations.ColumnTransformer;

import com.arcrm.service.ExtnAttributesConverter;

import jakarta.annotation.Generated;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "reports")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Report {
    @Id
    @Column(name = "report_id")
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long reportId;

    @Column(name = "report_name")
    private String reportName;

    @Column(name = "report_description")
    private String reportDescription;

    @Column(name = "report_type")
    private String reportType;

    @Column(name = "report_for")
    private String reportFor;

    @Column(name = "report_Entity")
    private String reportEntity;

	@Column(name = "field_selection", columnDefinition = "text")
	private String fieldSelection;

    @Column(name = "filter_criteria", columnDefinition = "text")
    private String filterCriteria;

    @Column(name = "filters", columnDefinition = "text")
    private String filters;

    @Column(name = "group_selection", columnDefinition = "text")
    private String groupSelection;

    @Column(name = "private")
    private Boolean privateReport;

    @Column(name = "created_by")
    private String createdBy;

    @Column(name = "created_at")
    private LocalDate createdAt;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "updated_at")
    private LocalDate updatedAt;
}
