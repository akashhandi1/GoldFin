package com.GoldFin.goldfin.dto.sales;

import com.GoldFin.goldfin.enums.Purity;

import java.math.BigDecimal;

/**
 * Response payload for a single bill line item.
 */
public record BillItemResponse(
        Long id,
        Long jewelleryItemId,
        String description,
        Purity purity,
        BigDecimal weight,
        BigDecimal ratePerGram,
        BigDecimal makingCharges,
        Integer quantity,
        BigDecimal lineTotal) {
}
