package com.GoldFin.goldfin.service;

import com.GoldFin.goldfin.enums.LoanStatus;
import com.GoldFin.goldfin.repository.BillRepository;
import com.GoldFin.goldfin.repository.ExpenseRepository;
import com.GoldFin.goldfin.repository.GoldLoanRepository;
import com.GoldFin.goldfin.repository.LoanPaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    private final BillRepository billRepository;
    private final LoanPaymentRepository loanPaymentRepository;
    private final ExpenseRepository expenseRepository;
    private final GoldLoanRepository goldLoanRepository;

    public ReportService(BillRepository billRepository,
                         LoanPaymentRepository loanPaymentRepository,
                         ExpenseRepository expenseRepository,
                         GoldLoanRepository goldLoanRepository) {
        this.billRepository = billRepository;
        this.loanPaymentRepository = loanPaymentRepository;
        this.expenseRepository = expenseRepository;
        this.goldLoanRepository = goldLoanRepository;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> salesReport(LocalDate start, LocalDate end) {
        LocalDate from = startOrDefault(start);
        LocalDate to = endOrDefault(end);

        List<Map<String, Object>> daily = new ArrayList<>();
        for (Object[] row : billRepository.dailySalesBetween(from, to)) {
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("day", row[0]);
            point.put("total", nz((BigDecimal) row[1]));
            daily.add(point);
        }

        Map<String, Object> result = baseRange(from, to);
        result.put("totalSales", nz(billRepository.totalSalesBetween(from, to)));
        result.put("totalGst", nz(billRepository.totalGstBetween(from, to)));
        result.put("billCount", daily.size());
        result.put("dailySeries", daily);
        return result;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> collectionReport(LocalDate start, LocalDate end) {
        LocalDate from = startOrDefault(start);
        LocalDate to = endOrDefault(end);

        Map<String, Object> result = baseRange(from, to);
        result.put("totalCollected", nz(loanPaymentRepository.collectedBetween(from, to)));
        result.put("interestEarned", nz(loanPaymentRepository.interestEarnedBetween(from, to)));
        return result;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> expenseReport(LocalDate start, LocalDate end) {
        LocalDate from = startOrDefault(start);
        LocalDate to = endOrDefault(end);

        List<Map<String, Object>> byCategory = new ArrayList<>();
        for (Object[] row : expenseRepository.totalsByCategory(from, to)) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("category", row[0]);
            entry.put("total", nz((BigDecimal) row[1]));
            byCategory.add(entry);
        }

        Map<String, Object> result = baseRange(from, to);
        result.put("total", nz(expenseRepository.totalBetween(from, to)));
        result.put("byCategory", byCategory);
        return result;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> gstReport(LocalDate start, LocalDate end) {
        LocalDate from = startOrDefault(start);
        LocalDate to = endOrDefault(end);

        Map<String, Object> result = baseRange(from, to);
        result.put("totalGst", nz(billRepository.totalGstBetween(from, to)));
        result.put("totalSales", nz(billRepository.totalSalesBetween(from, to)));
        return result;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> profitReport(LocalDate start, LocalDate end) {
        LocalDate from = startOrDefault(start);
        LocalDate to = endOrDefault(end);

        BigDecimal sales = nz(billRepository.totalSalesBetween(from, to));
        BigDecimal expenses = nz(expenseRepository.totalBetween(from, to));

        Map<String, Object> result = baseRange(from, to);
        result.put("totalSales", sales);
        result.put("totalExpenses", expenses);
        result.put("profit", sales.subtract(expenses));
        return result;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> outstandingReport() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("totalOutstanding", nz(goldLoanRepository.totalOutstanding()));
        result.put("activeLoans", goldLoanRepository.countByStatus(LoanStatus.ACTIVE));
        result.put("overdueLoans", goldLoanRepository.countByStatus(LoanStatus.OVERDUE));
        return result;
    }

    private Map<String, Object> baseRange(LocalDate from, LocalDate to) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("start", from);
        result.put("end", to);
        return result;
    }

    private LocalDate startOrDefault(LocalDate start) {
        return start != null ? start : LocalDate.now().withDayOfMonth(1);
    }

    private LocalDate endOrDefault(LocalDate end) {
        return end != null ? end : LocalDate.now();
    }

    private BigDecimal nz(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
