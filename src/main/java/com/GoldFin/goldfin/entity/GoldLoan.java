package com.GoldFin.goldfin.entity;

import com.GoldFin.goldfin.enums.InstallmentFrequency;
import com.GoldFin.goldfin.enums.LoanStatus;
import com.GoldFin.goldfin.enums.Purity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "gold_loans", indexes = {
        @Index(name = "idx_loan_number", columnList = "loan_number", unique = true),
        @Index(name = "idx_loan_due", columnList = "due_date")
})
public class GoldLoan extends BaseEntity {

    @Column(name = "loan_number", nullable = false, unique = true, length = 40)
    private String loanNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "gold_type", length = 80)
    private String goldType;

    @Enumerated(EnumType.STRING)
    @Column(length = 12)
    private Purity purity = Purity.K22;

    @Column(precision = 12, scale = 3)
    private BigDecimal weight = BigDecimal.ZERO;

    @Column(name = "ornament_description", length = 400)
    private String ornamentDescription;

    @Column(name = "photo_url", length = 255)
    private String photoUrl;

    @Column(name = "current_gold_rate", precision = 12, scale = 2)
    private BigDecimal currentGoldRate = BigDecimal.ZERO;

    @Column(name = "loan_amount", nullable = false, precision = 14, scale = 2)
    private BigDecimal loanAmount = BigDecimal.ZERO;

    /** Monthly interest rate (percent). */
    @Column(name = "interest_rate_percent", precision = 6, scale = 2)
    private BigDecimal interestRatePercent = BigDecimal.ZERO;

    @Column(name = "loan_date", nullable = false)
    private LocalDate loanDate = LocalDate.now();

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "duration_days")
    private Integer durationDays;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private InstallmentFrequency frequency = InstallmentFrequency.MONTHLY;

    @Column(name = "custom_interval_days")
    private Integer customIntervalDays;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private LoanStatus status = LoanStatus.ACTIVE;

    @Column(name = "outstanding_principal", precision = 14, scale = 2)
    private BigDecimal outstandingPrincipal = BigDecimal.ZERO;

    @Column(name = "total_interest_accrued", precision = 14, scale = 2)
    private BigDecimal totalInterestAccrued = BigDecimal.ZERO;

    @Column(name = "total_paid", precision = 14, scale = 2)
    private BigDecimal totalPaid = BigDecimal.ZERO;

    @Column(name = "penalty_amount", precision = 14, scale = 2)
    private BigDecimal penaltyAmount = BigDecimal.ZERO;

    @Column(name = "release_date")
    private LocalDate releaseDate;

    @Column(name = "release_certificate_no", length = 40)
    private String releaseCertificateNo;

    @OneToMany(mappedBy = "loan", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("installmentNumber ASC")
    private List<LoanInstallment> installments = new ArrayList<>();

    @OneToMany(mappedBy = "loan", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("paymentDate ASC")
    private List<LoanPayment> payments = new ArrayList<>();

    public void addInstallment(LoanInstallment i) {
        i.setLoan(this);
        this.installments.add(i);
    }

    public void addPayment(LoanPayment p) {
        p.setLoan(this);
        this.payments.add(p);
    }
}
