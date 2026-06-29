package com.GoldFin.goldfin.dto.inventory;

import jakarta.validation.constraints.NotBlank;

public record CategoryRequest(
        @NotBlank String name,
        String description,
        Long parentId
) {
}
