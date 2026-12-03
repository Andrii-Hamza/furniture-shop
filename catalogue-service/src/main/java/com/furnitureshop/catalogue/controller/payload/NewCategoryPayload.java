package com.furnitureshop.catalogue.controller.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Body of "create category" request, e.g. {"name": "Кутові дивани", "parentId": 1}.
 * parentId: null or missing = top-level category. Its existence and depth are checked by the service.
 */
public record NewCategoryPayload(

        @NotBlank(message = "{catalogue.categories.errors.name_is_blank}")
        @Size(max = 100, message = "{catalogue.categories.errors.name_size_is_invalid}")
        String name,

        Integer parentId) {
}
