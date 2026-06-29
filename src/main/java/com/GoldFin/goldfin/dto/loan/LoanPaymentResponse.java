package com.GoldFin.goldfin.dto.loan;

import com.GoldFin.goldfin.enums.PaymentMode;
import com.GoldFin.goldfin.enums.PaymentType;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Read model for a recorded loan payment / receipt.
 */
public record LoanPaymentResponse(
        Long id,
        String receiptNumber,
        LocalDate paymentDate,
        BigDecimal amount,
        BigDecimal principalComponent,
        BigDecimal interestComponent,
        BigDecimal penaltyComponent,
        PaymentType paymentType,
        PaymentMode paymentMode,
        BigDecimal balanceAfter,
        String notes) {
}
