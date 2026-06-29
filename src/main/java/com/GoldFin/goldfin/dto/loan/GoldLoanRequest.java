package com.GoldFin.goldfin.dto.loan;

import com.GoldFin.goldfin.enums.InstallmentFrequency;
import com.GoldFin.goldfin.enums.Purity;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Payload for creating a new gold loan.
 */
public record GoldLoanRequest(
        @NotNull Long customerId,
        String goldType,
        Purity purity,
        BigDecimal weight,
        String ornamentDescription,
        String photoUrl,
        BigDecimal currentGoldRate,
        @NotNull BigDecimal loanAmount,
        @NotNull BigDecimal interestRatePercent,
        LocalDate loanDate,
        Integer durationDays,
        InstallmentFrequency frequency,
        Integer customIntervalDays) {
}
