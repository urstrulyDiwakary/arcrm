package com.arcrm.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "task_transition")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TaskTransition {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long id;

    @Column(name = "task_id")
    private Long taskId;

    @Column(name = "task_name")
    private String taskName;

    @Column(name = "comments")
    private String comments;

    @Column(name = "car")
    private String car;

    @Column(name = "site_visit_image", columnDefinition = "bytea")
    private byte[] siteVisitImage;
    
    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private TaskStatus Status;

    @Column(name = "assigned_to")
    private String assignedTo;

    @Column(name = "created_time")
    private LocalDateTime createdTime;

    @Column(name = "modified_time")
    private LocalDateTime modifiedTime;

    @Column(name = "field_executive")
    private String fieldExecutive;
}
