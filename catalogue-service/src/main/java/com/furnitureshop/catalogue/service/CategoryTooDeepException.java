package com.furnitureshop.catalogue.service;

/**
 * A subcategory was requested inside a subcategory: categories have max 2 levels.
 * A dedicated type (not IllegalArgumentException), so the controller maps exactly this case to 400
 * and never shows the message of some unrelated IllegalArgumentException from a library.
 * The message is a key in messages.properties.
 */
public class CategoryTooDeepException extends RuntimeException {

    public CategoryTooDeepException() {
        super("catalogue.errors.category.too_deep");
    }
}
