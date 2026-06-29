package com.GoldFin.goldfin.dto.inventory;

import com.GoldFin.goldfin.enums.Purity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record JewelleryItemResponse(
        Long id,
        String name,
        Long categoryId,
        String categoryName,
        Purity purity,
        BigDecimal grossWeight,
        BigDecimal netWeight,
        BigDecimal stoneWeight,
        BigDecimal makingCharges,
        BigDecimal wastagePercent,
        String hallmarkNumber,
        String sku,
        String barcode,
        String qrCode,
        String supplier,
        BigDecimal purchaseCost,
        BigDecimal sellingPrice,
        Integer stockQuantity,
        Integer lowStockThreshold,
        String location,
        String imageUrl,
        boolean lowStock,
        boolean active,
        LocalDateTime createdAt
) {
}
