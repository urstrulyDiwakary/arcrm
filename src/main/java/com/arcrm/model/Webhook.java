package com.arcrm.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "webhooks")
public class Webhook {

    @Id
    private Long id;
    private String name;
    private String url;
    private String module;
    private String leadSource;
}
