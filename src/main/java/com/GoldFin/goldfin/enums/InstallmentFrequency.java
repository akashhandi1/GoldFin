package com.GoldFin.goldfin.enums;

/**
 * Repayment schedule frequency for gold loans.
 * CUSTOM uses a custom number of days between installments.
 */
public enum InstallmentFrequency {
    WEEKLY(7),
    FORTNIGHTLY(15),
    MONTHLY(30),
    QUARTERLY(90),
    CUSTOM(0);

    private final int days;

    InstallmentFrequency(int days) {
        this.days = days;
    }

    public int getDays() {
        return days;
    }
}
