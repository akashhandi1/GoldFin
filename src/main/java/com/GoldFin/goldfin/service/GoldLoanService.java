package com.GoldFin.goldfin.service;

import com.GoldFin.goldfin.dto.common.PageResponse;
import com.GoldFin.goldfin.dto.loan.GoldLoanRequest;
import com.GoldFin.goldfin.dto.loan.GoldLoanResponse;
import com.GoldFin.goldfin.dto.loan.InstallmentResponse;
import com.GoldFin.goldfin.dto.loan.LoanAlertsResponse;
import com.GoldFin.goldfin.dto.loan.LoanPaymentRequest;
import com.GoldFin.goldfin.dto.loan.LoanPaymentResponse;
import com.GoldFin.goldfin.entity.Customer;
import com.GoldFin.goldfin.entity.GoldLoan;
import com.GoldFin.goldfin.entity.LoanInstallment;
import com.GoldFin.goldfin.entity.LoanPayment;
import com.GoldFin.goldfin.enums.InstallmentFrequency;
import com.GoldFin.goldfin.enums.InstallmentStatus;
import com.GoldFin.goldfin.enums.LoanStatus;
import com.GoldFin.goldfin.enums.PaymentMode;
import com.GoldFin.goldfin.enums.PaymentType;
import com.GoldFin.goldfin.enums.Purity;
import com.GoldFin.goldfin.exception.BadRequestException;
import com.GoldFin.goldfin.exception.ResourceNotFoundException;
import com.GoldFin.goldfin.repository.CustomerRepository;
import com.GoldFin.goldfin.repository.GoldLoanRepository;
import com.GoldFin.goldfin.repository.LoanPaymentRepository;
import com.GoldFin.goldfin.util.PdfService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Core lifecycle service for gold loans: creation with an installment schedule,
 * payment intake, gold release and due-date alerts.
 */
@Service
public class GoldLoanService {

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd");
    private static final List<LoanStatus> OPEN_STATUSES = List.of(LoanStatus.ACTIVE, LoanStatus.OVERDUE);

    private final GoldLoanRepository goldLoanRepository;
    private final LoanPaymentRepository loanPaymentRepository;
    private final CustomerRepository customerRepository;
    private final AuditService auditService;
    private final NotificationService notificationService;
    private final PdfService pdfService;

    public GoldLoanService(GoldLoanRepository goldLoanRepository,
                           LoanPaymentRepository loanPaymentRepository,
                           CustomerRepository customerRepository,
                           AuditService auditService,
                           NotificationService notificationService,
                           PdfService pdfService) {
        this.goldLoanRepository = goldLoanRepository;
        this.loanPaymentRepository = loanPaymentRepository;
        this.customerRepository = customerRepository;
        this.auditService = auditService;
        this.notificationService = notificationService;
        this.pdfService = pdfService;
    }

    // ---------------------------------------------------------------------
    // Create
    // ---------------------------------------------------------------------

    @Transactional
    public GoldLoanResponse create(GoldLoanRequest request) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", request.customerId()));

        GoldLoan loan = new GoldLoan();
        loan.setCustomer(customer);
        loan.setLoanNumber("GL-" + LocalDate.now().format(STAMP) + "-" + last5());
        loan.setGoldType(request.goldType());
        loan.setPurity(request.purity() != null ? request.purity() : Purity.K22);
        loan.setWeight(zeroIfNull(request.weight()));
        loan.setOrnamentDescription(request.ornamentDescription());
        loan.setPhotoUrl(request.photoUrl());
        loan.setCurrentGoldRate(money(zeroIfNull(request.currentGoldRate())));

        BigDecimal loanAmount = money(zeroIfNull(request.loanAmount()));
        loan.setLoanAmount(loanAmount);
        BigDecimal interestRatePercent = zeroIfNull(request.interestRatePercent());
        loan.setInterestRatePercent(interestRatePercent);

        LocalDate loanDate = request.loanDate() != null ? request.loanDate() : LocalDate.now();
        loan.setLoanDate(loanDate);

        InstallmentFrequency frequency = request.frequency() != null ? request.frequency() : InstallmentFrequency.MONTHLY;
        loan.setFrequency(frequency);
        loan.setCustomIntervalDays(request.customIntervalDays());

        int intervalDays = frequency == InstallmentFrequency.CUSTOM
                ? (request.customIntervalDays() != null ? request.customIntervalDays() : 0)
                : frequency.getDays();
        if (intervalDays <= 0) {
            throw new BadRequestException("Installment interval (days) must be greater than zero");
        }

        Integer durationDays = request.durationDays();
        if (durationDays == null) {
            durationDays = intervalDays * 3;
        }
        loan.setDurationDays(durationDays);
        loan.setDueDate(loanDate.plusDays(durationDays));

        int numberOfInstallments = Math.max(1, Math.round((float) durationDays / intervalDays));

        loan.setStatus(LoanStatus.ACTIVE);
        loan.setOutstandingPrincipal(loanAmount);
        loan.setTotalInterestAccrued(BigDecimal.ZERO);
        loan.setTotalPaid(BigDecimal.ZERO);
        loan.setPenaltyAmount(BigDecimal.ZERO);

        buildSchedule(loan, loanAmount, interestRatePercent, intervalDays, numberOfInstallments);

        GoldLoan saved = goldLoanRepository.save(loan);
        auditService.log("CREATE", "GoldLoan", saved.getId(),
                "Created loan " + saved.getLoanNumber() + " for " + customer.getName());
        return toLoanResponse(saved);
    }

    private void buildSchedule(GoldLoan loan, BigDecimal loanAmount, BigDecimal interestRatePercent,
                               int intervalDays, int n) {
        BigDecimal rate = interestRatePercent.divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP);
        BigDecimal intervalFactor = BigDecimal.valueOf(intervalDays)
                .divide(BigDecimal.valueOf(30), 10, RoundingMode.HALF_UP);

        BigDecimal principalPerInstallment = loanAmount.divide(BigDecimal.valueOf(n), 2, RoundingMode.HALF_UP);
        BigDecimal remainingPrincipal = loanAmount;
        BigDecimal principalAllocated = BigDecimal.ZERO;

        for (int i = 1; i <= n; i++) {
            BigDecimal principalDue;
            if (i == n) {
                // Last installment absorbs the rounding remainder.
                principalDue = loanAmount.subtract(principalAllocated).setScale(2, RoundingMode.HALF_UP);
            } else {
                principalDue = principalPerInstallment;
            }
            principalAllocated = principalAllocated.add(principalDue);

            BigDecimal interestDue = remainingPrincipal.multiply(rate).multiply(intervalFactor)
                    .setScale(2, RoundingMode.HALF_UP);
            BigDecimal totalDue = principalDue.add(interestDue).setScale(2, RoundingMode.HALF_UP);

            remainingPrincipal = remainingPrincipal.subtract(principalDue).setScale(2, RoundingMode.HALF_UP);

            LoanInstallment installment = new LoanInstallment();
            installment.setInstallmentNumber(i);
            installment.setDueDate(loan.getLoanDate().plusDays((long) intervalDays * i));
            installment.setPrincipalDue(principalDue);
            installment.setInterestDue(interestDue);
            installment.setTotalDue(totalDue);
            installment.setPaidAmount(BigDecimal.ZERO);
            installment.setPenalty(BigDecimal.ZERO);
            installment.setRemainingBalance(remainingPrincipal.max(BigDecimal.ZERO));
            installment.setStatus(InstallmentStatus.PENDING);
            loan.addInstallment(installment);
        }
    }

    // ---------------------------------------------------------------------
    // Reads
    // ---------------------------------------------------------------------

    @Transactional(readOnly = true)
    public GoldLoanResponse getById(Long id) {
        return toLoanResponse(findEntity(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<GoldLoanResponse> search(String q, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "loanDate"));
        Page<GoldLoan> result = goldLoanRepository.search(q, pageable);
        return PageResponse.of(result, this::toLoanResponse);
    }

    @Transactional(readOnly = true)
    public List<GoldLoanResponse> byCustomer(Long customerId) {
        return goldLoanRepository.findByCustomerIdOrderByLoanDateDesc(customerId).stream()
                .map(this::toLoanResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public LoanAlertsResponse alerts() {
        LocalDate today = LocalDate.now();
        LocalDate tomorrow = today.plusDays(1);

        List<GoldLoanResponse> dueToday = mapAll(goldLoanRepository.findDueBetween(today, today, OPEN_STATUSES));
        List<GoldLoanResponse> dueTomorrow = mapAll(goldLoanRepository.findDueBetween(tomorrow, tomorrow, OPEN_STATUSES));
        List<GoldLoanResponse> overdue = mapAll(goldLoanRepository.findOverdue(today, OPEN_STATUSES));
        List<GoldLoanResponse> upcoming = mapAll(
                goldLoanRepository.findDueBetween(today.plusDays(1), today.plusDays(7), OPEN_STATUSES));

        return new LoanAlertsResponse(dueToday, dueTomorrow, overdue, upcoming);
    }

    @Transactional(readOnly = true)
    public byte[] receiptPdf(Long loanId, Long paymentId) {
        GoldLoan loan = findEntity(loanId);
        LoanPayment payment = loanPaymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("LoanPayment", "id", paymentId));
        if (payment.getLoan() == null || !loanId.equals(payment.getLoan().getId())) {
            throw new BadRequestException("Payment does not belong to loan " + loanId);
        }
        return pdfService.generateLoanReceipt(loan, payment);
    }

    // ---------------------------------------------------------------------
    // Payment
    // ---------------------------------------------------------------------

    @Transactional
    public GoldLoanResponse receivePayment(Long loanId, LoanPaymentRequest request) {
        GoldLoan loan = findEntity(loanId);

        BigDecimal amount = money(zeroIfNull(request.amount()));
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Payment amount must be greater than zero");
        }
        BigDecimal penaltyComponent = money(zeroIfNull(request.penalty()));

        BigDecimal unpaidInterest = loan.getInstallments().stream()
                .filter(i -> i.getStatus() != InstallmentStatus.PAID)
                .map(LoanInstallment::getInterestDue)
                .filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal interestComponent = amount.min(unpaidInterest).setScale(2, RoundingMode.HALF_UP);
        BigDecimal principalComponent = amount.subtract(interestComponent).setScale(2, RoundingMode.HALF_UP);

        BigDecimal newOutstanding = loan.getOutstandingPrincipal().subtract(principalComponent)
                .max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        loan.setOutstandingPrincipal(newOutstanding);
        loan.setTotalPaid(zeroIfNull(loan.getTotalPaid()).add(amount).setScale(2, RoundingMode.HALF_UP));
        loan.setTotalInterestAccrued(
                zeroIfNull(loan.getTotalInterestAccrued()).add(interestComponent).setScale(2, RoundingMode.HALF_UP));
        loan.setPenaltyAmount(
                zeroIfNull(loan.getPenaltyAmount()).add(penaltyComponent).setScale(2, RoundingMode.HALF_UP));

        applyToInstallments(loan, amount);

        if (newOutstanding.compareTo(BigDecimal.ZERO) <= 0) {
            loan.setStatus(LoanStatus.CLOSED);
        }

        LoanPayment payment = new LoanPayment();
        payment.setReceiptNumber("RC-" + LocalDate.now().format(STAMP) + "-" + last5());
        payment.setPaymentDate(request.paymentDate() != null ? request.paymentDate() : LocalDate.now());
        payment.setAmount(amount);
        payment.setPrincipalComponent(principalComponent);
        payment.setInterestComponent(interestComponent);
        payment.setPenaltyComponent(penaltyComponent);
        payment.setPaymentType(request.paymentType() != null ? request.paymentType() : PaymentType.PARTIAL);
        payment.setPaymentMode(request.paymentMode() != null ? request.paymentMode() : PaymentMode.CASH);
        payment.setBalanceAfter(newOutstanding);
        payment.setNotes(request.notes());
        loan.addPayment(payment);

        GoldLoan saved = goldLoanRepository.save(loan);
        auditService.log("PAYMENT", "GoldLoan", saved.getId(),
                "Received " + amount + " on loan " + saved.getLoanNumber()
                        + " (receipt " + payment.getReceiptNumber() + ")");

        Customer customer = saved.getCustomer();
        if (customer != null) {
            notificationService.sendSms(customer.getMobile(),
                    "Payment received: " + amount + " for loan " + saved.getLoanNumber()
                            + ". Outstanding: " + newOutstanding);
        }

        return toLoanResponse(saved);
    }

    private void applyToInstallments(GoldLoan loan, BigDecimal amount) {
        BigDecimal pool = amount;
        for (LoanInstallment inst : loan.getInstallments()) {
            if (pool.compareTo(BigDecimal.ZERO) <= 0) {
                break;
            }
            if (inst.getStatus() == InstallmentStatus.PAID) {
                continue;
            }
            BigDecimal totalDue = zeroIfNull(inst.getTotalDue());
            BigDecimal alreadyPaid = zeroIfNull(inst.getPaidAmount());
            BigDecimal owed = totalDue.subtract(alreadyPaid);
            if (owed.compareTo(BigDecimal.ZERO) <= 0) {
                inst.setStatus(InstallmentStatus.PAID);
                continue;
            }
            BigDecimal applied = pool.min(owed).setScale(2, RoundingMode.HALF_UP);
            inst.setPaidAmount(alreadyPaid.add(applied).setScale(2, RoundingMode.HALF_UP));
            pool = pool.subtract(applied);
            if (inst.getPaidAmount().compareTo(totalDue) >= 0) {
                inst.setStatus(InstallmentStatus.PAID);
            } else {
                inst.setStatus(InstallmentStatus.PARTIAL);
            }
        }
    }

    // ---------------------------------------------------------------------
    // Release
    // ---------------------------------------------------------------------

    @Transactional
    public GoldLoanResponse releaseGold(Long loanId) {
        GoldLoan loan = findEntity(loanId);
        if (zeroIfNull(loan.getOutstandingPrincipal()).compareTo(BigDecimal.ZERO) > 0) {
            throw new BadRequestException("Settle the loan before release");
        }
        loan.setStatus(LoanStatus.RELEASED);
        loan.setReleaseDate(LocalDate.now());
        loan.setReleaseCertificateNo("REL-" + LocalDate.now().format(STAMP) + "-" + last5());

        GoldLoan saved = goldLoanRepository.save(loan);
        auditService.log("RELEASE", "GoldLoan", saved.getId(),
                "Released gold for loan " + saved.getLoanNumber()
                        + " (certificate " + saved.getReleaseCertificateNo() + ")");
        return toLoanResponse(saved);
    }

    // ---------------------------------------------------------------------
    // Helpers / mappers
    // ---------------------------------------------------------------------

    private GoldLoan findEntity(Long id) {
        return goldLoanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("GoldLoan", "id", id));
    }

    private List<GoldLoanResponse> mapAll(List<GoldLoan> loans) {
        return loans.stream().map(this::toLoanResponse).toList();
    }

    private static String last5() {
        return String.format("%05d", System.currentTimeMillis() % 100000);
    }

    private static BigDecimal zeroIfNull(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private static BigDecimal money(BigDecimal value) {
        return zeroIfNull(value).setScale(2, RoundingMode.HALF_UP);
    }

    private GoldLoanResponse toLoanResponse(GoldLoan loan) {
        Customer customer = loan.getCustomer();
        List<InstallmentResponse> installments = loan.getInstallments().stream()
                .map(this::toInstallmentResponse)
                .toList();
        List<LoanPaymentResponse> payments = loan.getPayments().stream()
                .map(this::toPaymentResponse)
                .toList();

        return new GoldLoanResponse(
                loan.getId(),
                loan.getLoanNumber(),
                customer != null ? customer.getId() : null,
                customer != null ? customer.getName() : null,
                loan.getGoldType(),
                loan.getPurity(),
                loan.getWeight(),
                loan.getOrnamentDescription(),
                loan.getCurrentGoldRate(),
                loan.getLoanAmount(),
                loan.getInterestRatePercent(),
                loan.getLoanDate(),
                loan.getDueDate(),
                loan.getDurationDays(),
                loan.getFrequency(),
                loan.getStatus(),
                loan.getOutstandingPrincipal(),
                loan.getTotalInterestAccrued(),
                loan.getTotalPaid(),
                loan.getPenaltyAmount(),
                loan.getReleaseDate(),
                loan.getReleaseCertificateNo(),
                installments,
                payments);
    }

    private InstallmentResponse toInstallmentResponse(LoanInstallment i) {
        return new InstallmentResponse(
                i.getId(),
                i.getInstallmentNumber(),
                i.getDueDate(),
                i.getPrincipalDue(),
                i.getInterestDue(),
                i.getTotalDue(),
                i.getPaidAmount(),
                i.getPenalty(),
                i.getRemainingBalance(),
                i.getStatus());
    }

    private LoanPaymentResponse toPaymentResponse(LoanPayment p) {
        return new LoanPaymentResponse(
                p.getId(),
                p.getReceiptNumber(),
                p.getPaymentDate(),
                p.getAmount(),
                p.getPrincipalComponent(),
                p.getInterestComponent(),
                p.getPenaltyComponent(),
                p.getPaymentType(),
                p.getPaymentMode(),
                p.getBalanceAfter(),
                p.getNotes());
    }
}
