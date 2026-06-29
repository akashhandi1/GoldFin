package com.GoldFin.goldfin.dto.loan;

import com.GoldFin.goldfin.enums.InstallmentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Read model for a single installment row in a loan's repayment schedule.
 */
public record InstallmentResponse(
        Long id,
        Integer installmentNumber,
        LocalDate dueDate,
        BigDecimal principalDue,
        BigDecimal interestDue,
        BigDecimal totalDue,
        BigDecimal paidAmount,
        BigDecimal penalty,
        BigDecimal remainingBalance,
        InstallmentStatus status) {
}
