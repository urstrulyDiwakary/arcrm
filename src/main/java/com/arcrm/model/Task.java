package com.arcrm.model;

import java.time.LocalDateTime;
import java.util.Map;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Task {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Long taskId;
	private String taskName;
	private String description;
	
	@Enumerated(EnumType.STRING)
	private TaskStatus status;
	private LocalDateTime dueDate;
	private String assignedTo;
	private String assignedToEmail;

	@ManyToOne
	@JoinColumn(name = "lead_id")
	private Lead lead;
	
	private String comments;
	
	private LocalDateTime createdTime;
	private LocalDateTime modifiedTime;
	private LocalDateTime lastViewed;
	
	private String oppurtunity;
	
	private String referenceLink;

	private String car;

	private String createdBy;
	
    @Lob
    @Column(name = "site_visit_image")
    private byte[] siteVisitImage;

	private String fieldExecutive;
	private String fieldExecutiveEmail;
}
