package com.furnitureshop.customer.entity;

/**
 * Colour of a product, e.g. id = 2, name = "Сірий", hex = "#808080" (validated by catalogue-service).
 */
public record Color(Integer id, String name, String hex) {
}
