package com.GoldFin.goldfin.entity;

import com.GoldFin.goldfin.enums.PaymentMode;
import com.GoldFin.goldfin.enums.PaymentType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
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
@Table(name = "loan_payments", indexes = {
        @Index(name = "idx_payment_receipt", columnList = "receipt_number", unique = true)
})
public class LoanPayment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loan_id", nullable = false)
    private GoldLoan loan;

    @Column(name = "receipt_number", nullable = false, unique = true, length = 40)
    private String receiptNumber;

    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate = LocalDate.now();

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal amount = BigDecimal.ZERO;

    @Column(name = "principal_component", precision = 14, scale = 2)
    private BigDecimal principalComponent = BigDecimal.ZERO;

    @Column(name = "interest_component", precision = 14, scale = 2)
    private BigDecimal interestComponent = BigDecimal.ZERO;

    @Column(name = "penalty_component", precision = 14, scale = 2)
    private BigDecimal penaltyComponent = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_type", length = 20)
    private PaymentType paymentType = PaymentType.PARTIAL;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_mode", length = 16)
    private PaymentMode paymentMode = PaymentMode.CASH;

    @Column(name = "balance_after", precision = 14, scale = 2)
    private BigDecimal balanceAfter = BigDecimal.ZERO;

    @Column(length = 400)
    private String notes;
}
