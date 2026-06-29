package com.GoldFin.goldfin.dto.sales;

import com.GoldFin.goldfin.enums.Purity;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Request payload for a single line item on a bill.
 */
public record BillItemRequest(
        Long jewelleryItemId,
        @NotBlank String description,
        Purity purity,
        BigDecimal weight,
        BigDecimal ratePerGram,
        BigDecimal makingCharges,
        @NotNull @Min(1) Integer quantity) {
}
