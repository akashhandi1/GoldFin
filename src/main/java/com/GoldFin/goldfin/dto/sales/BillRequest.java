package com.GoldFin.goldfin.dto.sales;

import com.GoldFin.goldfin.enums.PaymentMode;
import jakarta.validation.constraints.NotEmpty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Request payload for creating a sales bill.
 */
public record BillRequest(
        Long customerId,
        LocalDate billDate,
        BigDecimal goldRatePerGram,
        BigDecimal gstPercent,
        BigDecimal discount,
        BigDecimal oldGoldValue,
        BigDecimal paidAmount,
        PaymentMode paymentMode,
        String notes,
        @NotEmpty List<BillItemRequest> items) {
}
