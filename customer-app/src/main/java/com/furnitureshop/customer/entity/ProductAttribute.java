package com.furnitureshop.customer.entity;

/**
 * One row of the specifications table on the product card, e.g. name = "Каркас", value = "сосна".
 */
public record ProductAttribute(String name, String value) {
}
