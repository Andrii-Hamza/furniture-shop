package com.furnitureshop.customer.entity;

/**
 * Category of a product with its parent: "Кутові дивани" -> parent "Дивани". parent = null for a top-level category.
 */
public record Category(Integer id, String name, Category parent) {
}
