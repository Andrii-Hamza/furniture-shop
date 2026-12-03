package com.furnitureshop.catalogue.controller.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * One specification row in a request, e.g. {"name": "Каркас", "value": "сосна"}.
 */
public record ProductAttributePayload(

        @NotBlank(message = "{catalogue.products.errors.attribute_name_is_blank}")
        @Size(max = 100, message = "{catalogue.products.errors.attribute_name_size_is_invalid}")
        String name,

        @NotBlank(message = "{catalogue.products.errors.attribute_value_is_blank}")
        @Size(max = 255, message = "{catalogue.products.errors.attribute_value_size_is_invalid}")
        String value) {
}
