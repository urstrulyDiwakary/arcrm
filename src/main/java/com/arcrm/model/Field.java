package com.arcrm.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "fields")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Field {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "label")
    private String label;

    @Column(name = "type")
    private String type;

    @Column(name = "is_required")
    private boolean isRequired;

    @Column(name = "is_visible")
    private boolean isVisible;

    @Column(name = "is_json_key")
    private boolean isJsonKey;

    @Column(name = "is_editable")
    private boolean isEditable;

    @Column(name = "options", columnDefinition = "TEXT")
    @Lob
    private String options;

    @Column(name = "display_order")
    private int displayOrder;

    @Column(name = "search_mode")
    private String searchMode;

    @Column(name = "need_for_mass_edit")
    private boolean needForMassEdit;

    @Column(name = "is_mapping_needed")
    private boolean isMappingNeeded;
}