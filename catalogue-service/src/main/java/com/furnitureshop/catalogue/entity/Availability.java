package com.furnitureshop.catalogue.entity;

/**
 * Stored as text (the enum name) in catalogue.product.availability; the DB check allows only these values.
 */
public enum Availability {
    IN_STOCK,
    ON_ORDER,
    OUT_OF_STOCK
}
