package com.arcrm.model;

import java.util.List;

import jakarta.annotation.Generated;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "distribution_rules")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DistributionRule {
    @Id
    @Column(name = "id",nullable = false, unique = true)
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long id; // Unique identifier for the rule

    @Column(name = "name")
    private String name; // Name of the distribution rule

    @OneToMany(fetch = jakarta.persistence.FetchType.EAGER)
    @JoinColumn(name = "users")
    private List<User> users; // Description of the rule

    @OneToOne(cascade = jakarta.persistence.CascadeType.ALL)
    @JoinColumn(name = "template")
    private Template template; // Template associated with the rule

}
