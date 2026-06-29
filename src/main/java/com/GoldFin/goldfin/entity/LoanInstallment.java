package com.GoldFin.goldfin.entity;

import com.GoldFin.goldfin.enums.InstallmentStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "loan_installments")
public class LoanInstallment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_id", nullable = false)
    private GoldLoan loan;

    @Column(name = "installment_number", nullable = false)
    private Integer installmentNumber;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "principal_due", precision = 14, scale = 2)
    private BigDecimal principalDue = BigDecimal.ZERO;

    @Column(name = "interest_due", precision = 14, scale = 2)
    private BigDecimal interestDue = BigDecimal.ZERO;

    @Column(name = "total_due", precision = 14, scale = 2)
    private BigDecimal totalDue = BigDecimal.ZERO;

    @Column(name = "paid_amount", precision = 14, scale = 2)
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @Column(precision = 14, scale = 2)
    private BigDecimal penalty = BigDecimal.ZERO;

    @Column(name = "remaining_balance", precision = 14, scale = 2)
    private BigDecimal remainingBalance = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(length = 12)
    private InstallmentStatus status = InstallmentStatus.PENDING;
}
