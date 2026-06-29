package com.GoldFin.goldfin.dto.inventory;

import com.GoldFin.goldfin.enums.Purity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record JewelleryItemRequest(
        @NotBlank String name,
        Long categoryId,
        Purity purity,
        @PositiveOrZero BigDecimal grossWeight,
        @PositiveOrZero BigDecimal netWeight,
        @PositiveOrZero BigDecimal stoneWeight,
        @PositiveOrZero BigDecimal makingCharges,
        @PositiveOrZero BigDecimal wastagePercent,
        String hallmarkNumber,
        String sku,
        String barcode,
        String supplier,
        @PositiveOrZero BigDecimal purchaseCost,
        @PositiveOrZero BigDecimal sellingPrice,
        @PositiveOrZero Integer stockQuantity,
        @PositiveOrZero Integer lowStockThreshold,
        String location,
        String imageUrl
) {
}
