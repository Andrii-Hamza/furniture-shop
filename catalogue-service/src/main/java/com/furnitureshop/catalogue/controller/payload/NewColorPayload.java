package com.furnitureshop.catalogue.controller.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Body of "create colour" request, e.g. {"name": "Сірий", "hex": "#808080"}. Limits repeat the catalogue.color table.
 */
public record NewColorPayload(

        @NotBlank(message = "{catalogue.colors.errors.name_is_blank}")
        @Size(max = 50, message = "{catalogue.colors.errors.name_size_is_invalid}")
        String name,

        @NotNull(message = "{catalogue.colors.errors.hex_is_invalid}")
        @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "{catalogue.colors.errors.hex_is_invalid}")
        String hex) {
}
