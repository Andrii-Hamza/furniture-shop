package com.furnitureshop.catalogue.entity;

/**
 * One row of the specifications table, e.g. name = "Каркас", value = "сосна".
 * Not a table: stored inside the JSON array catalogue.product.attributes.
 */
public record ProductAttribute(String name, String value) {
}
