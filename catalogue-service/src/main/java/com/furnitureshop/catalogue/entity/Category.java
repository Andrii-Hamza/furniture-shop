package com.furnitureshop.catalogue.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Category of products, max 2 levels: top level ("Дивани", parent = null) and subcategory ("Кутові дивани").
 */
@Entity
@Table(schema = "catalogue", name = "category")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** Unique within the parent, case-insensitive (DB index). */
    private String name;

    /**
     * null for a top-level category. LAZY: @ManyToOne is EAGER by default in JPA;
     * the parent is loaded explicitly with entity graphs where it is needed (JSON with breadcrumbs).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Category parent;
}
