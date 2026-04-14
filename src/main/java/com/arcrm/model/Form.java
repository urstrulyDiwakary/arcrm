package com.arcrm.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "forms")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Form {

    @Id
    @Column(name = "name")
    private String name;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(name = "form_id")
    @OrderBy("displayOrder ASC")
    private List<Group> groups;

    @Column(name = "label")
    private String label;

    @Column(name = "layout_name")
    private String layoutName;
}
