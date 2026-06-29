package com.GoldFin.goldfin.dto.expense;

import com.GoldFin.goldfin.enums.PaymentMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseRequest(
        @NotBlank String category,
        @NotBlank String title,
        @NotNull @Positive BigDecimal amount,
        LocalDate expenseDate,
        PaymentMode paymentMode,
        String vendor,
        String notes
) {
}
