package com.GoldFin.goldfin.dto.loan;

import com.GoldFin.goldfin.enums.PaymentMode;
import com.GoldFin.goldfin.enums.PaymentType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Payload for recording a payment against a gold loan.
 */
public record LoanPaymentRequest(
        @NotNull @Positive BigDecimal amount,
        PaymentType paymentType,
        PaymentMode paymentMode,
        BigDecimal penalty,
        LocalDate paymentDate,
        String notes) {
}
