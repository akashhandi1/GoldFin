package com.GoldFin.goldfin.dto.sales;

import com.GoldFin.goldfin.enums.BillStatus;
import com.GoldFin.goldfin.enums.PaymentMode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Response payload for a sales bill.
 */
public record BillResponse(
        Long id,
        String invoiceNumber,
        Long customerId,
        String customerName,
        LocalDate billDate,
        BigDecimal goldRatePerGram,
        BigDecimal subTotal,
        BigDecimal makingChargesTotal,
        BigDecimal discount,
        BigDecimal gstPercent,
        BigDecimal gstAmount,
        BigDecimal oldGoldValue,
        BigDecimal grandTotal,
        BigDecimal paidAmount,
        BigDecimal balance,
        PaymentMode paymentMode,
        BillStatus status,
        String notes,
        List<BillItemResponse> items,
        LocalDateTime createdAt) {
}
