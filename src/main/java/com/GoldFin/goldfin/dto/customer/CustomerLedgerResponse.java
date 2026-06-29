package com.GoldFin.goldfin.dto.customer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CustomerLedgerResponse(
        CustomerResponse customer,
        List<BillSummary> bills,
        List<LoanSummary> loans,
        BigDecimal totalPurchases,
        BigDecimal totalOutstandingLoans
) {
    public record BillSummary(
            String invoiceNumber,
            LocalDate billDate,
            BigDecimal grandTotal,
            BigDecimal balance,
            String status
    ) {
    }

    public record LoanSummary(
            String loanNumber,
            LocalDate loanDate,
            BigDecimal loanAmount,
            BigDecimal outstandingPrincipal,
            String status
    ) {
    }
}
