package com.GoldFin.goldfin.dto.loan;

import com.GoldFin.goldfin.enums.InstallmentFrequency;
import com.GoldFin.goldfin.enums.LoanStatus;
import com.GoldFin.goldfin.enums.Purity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Full read model for a gold loan, including its schedule and payment history.
 */
public record GoldLoanResponse(
        Long id,
        String loanNumber,
        Long customerId,
        String customerName,
        String goldType,
        Purity purity,
        BigDecimal weight,
        String ornamentDescription,
        BigDecimal currentGoldRate,
        BigDecimal loanAmount,
        BigDecimal interestRatePercent,
        LocalDate loanDate,
        LocalDate dueDate,
        Integer durationDays,
        InstallmentFrequency frequency,
        LoanStatus status,
        BigDecimal outstandingPrincipal,
        BigDecimal totalInterestAccrued,
        BigDecimal totalPaid,
        BigDecimal penaltyAmount,
        LocalDate releaseDate,
        String releaseCertificateNo,
        List<InstallmentResponse> installments,
        List<LoanPaymentResponse> payments) {
}
