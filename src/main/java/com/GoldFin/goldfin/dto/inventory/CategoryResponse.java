package com.GoldFin.goldfin.dto.inventory;

public record CategoryResponse(
        Long id,
        String name,
        String description,
        Long parentId,
        String parentName,
        boolean active
) {
}
