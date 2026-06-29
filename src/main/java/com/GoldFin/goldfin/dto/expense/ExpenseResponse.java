package com.GoldFin.goldfin.dto.expense;

import com.GoldFin.goldfin.enums.PaymentMode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ExpenseResponse(
        Long id,
        String category,
        String title,
        BigDecimal amount,
        LocalDate expenseDate,
        PaymentMode paymentMode,
        String vendor,
        String notes,
        LocalDateTime createdAt
) {
}
