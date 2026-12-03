package com.furnitureshop.catalogue.controller.payload;

import com.furnitureshop.catalogue.entity.Availability;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.UniqueElements;

import java.math.BigDecimal;
import java.util.List;

/**
 * Body of "create product" request. Limits repeat the constraints of the catalogue.product table.
 * message = "{key}": Spring Boot resolves the key from messages.properties.
 */
public record NewProductPayload(

        @NotBlank(message = "{catalogue.products.errors.name_is_blank}")
        @Size(min = 3, max = 100, message = "{catalogue.products.errors.name_size_is_invalid}")
        String name,

        @Size(max = 1000, message = "{catalogue.products.errors.description_size_is_invalid}")
        String description,

        @NotNull(message = "{catalogue.products.errors.price_is_null}")
        @DecimalMin(value = "0", inclusive = false, message = "{catalogue.products.errors.price_is_not_positive}")
        // numeric(10, 2) in the database: up to 8 digits before the decimal point and 2 after
        @Digits(integer = 8, fraction = 2, message = "{catalogue.products.errors.price_format_is_invalid}")
        BigDecimal price,

        // An unknown value (e.g. "SOLD") is rejected earlier, by JSON parsing: 400 without "errors"
        @NotNull(message = "{catalogue.products.errors.availability_is_null}")
        Availability availability,

        // Optional. @Valid: every element is validated by the constraints of ProductAttributePayload
        @Size(max = 30, message = "{catalogue.products.errors.attributes_size_is_invalid}")
        List<@Valid ProductAttributePayload> attributes,

        // Optional, in display order. Unknown ids are checked by the service (needs the database)
        @Size(max = 20, message = "{catalogue.products.errors.color_ids_size_is_invalid}")
        @UniqueElements(message = "{catalogue.products.errors.color_ids_are_not_unique}")
        List<@NotNull(message = "{catalogue.products.errors.color_id_is_null}") Integer> colorIds,

        // Optional. Existence is checked by the service
        Integer categoryId) {

    /**
     * Compact constructor: runs on every creation, also when Jackson builds the record from JSON.
     * Missing lists become empty lists, so the rest of the code never checks for null.
     */
    public NewProductPayload {
        attributes = attributes == null ? List.of() : attributes;
        colorIds = colorIds == null ? List.of() : colorIds;
    }
}
