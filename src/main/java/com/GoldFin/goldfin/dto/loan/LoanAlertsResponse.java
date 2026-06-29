package com.GoldFin.goldfin.dto.loan;

import java.util.List;

/**
 * Grouped collection of loans needing attention by due-date proximity.
 */
public record LoanAlertsResponse(
        List<GoldLoanResponse> dueToday,
        List<GoldLoanResponse> dueTomorrow,
        List<GoldLoanResponse> overdue,
        List<GoldLoanResponse> upcoming) {
}
