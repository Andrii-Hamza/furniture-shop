package com.furnitureshop.catalogue.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Colour from the dictionary catalogue.color, e.g. "Сірий", "#808080". Products refer to it via product_color.
 */
@Entity
@Table(schema = "catalogue", name = "color")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class Color {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    /** Shown next to "Колір:" on the product card. Unique, case-insensitive (DB index). */
    private String name;

    /** "#RRGGBB", the background of the swatch. */
    private String hex;
}
