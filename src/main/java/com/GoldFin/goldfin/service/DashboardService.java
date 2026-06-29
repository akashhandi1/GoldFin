package com.GoldFin.goldfin.service;

import com.GoldFin.goldfin.dto.dashboard.DashboardResponse;
import com.GoldFin.goldfin.entity.Customer;
import com.GoldFin.goldfin.enums.LoanStatus;
import com.GoldFin.goldfin.repository.BillRepository;
import com.GoldFin.goldfin.repository.CustomerRepository;
import com.GoldFin.goldfin.repository.ExpenseRepository;
import com.GoldFin.goldfin.repository.GoldLoanRepository;
import com.GoldFin.goldfin.repository.JewelleryItemRepository;
import com.GoldFin.goldfin.repository.LoanPaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private static final DateTimeFormatter DAY_LABEL = DateTimeFormatter.ofPattern("MM-dd");
    private static final DateTimeFormatter MONTH_LABEL = DateTimeFormatter.ofPattern("yyyy-MM");

    private final BillRepository billRepository;
    private final GoldLoanRepository goldLoanRepository;
    private final LoanPaymentRepository loanPaymentRepository;
    private final ExpenseRepository expenseRepository;
    private final JewelleryItemRepository jewelleryItemRepository;
    private final CustomerRepository customerRepository;

    public DashboardService(BillRepository billRepository,
                            GoldLoanRepository goldLoanRepository,
                            LoanPaymentRepository loanPaymentRepository,
                            ExpenseRepository expenseRepository,
                            JewelleryItemRepository jewelleryItemRepository,
                            CustomerRepository customerRepository) {
        this.billRepository = billRepository;
        this.goldLoanRepository = goldLoanRepository;
        this.loanPaymentRepository = loanPaymentRepository;
        this.expenseRepository = expenseRepository;
        this.jewelleryItemRepository = jewelleryItemRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResponse summary() {
        LocalDate today = LocalDate.now();
        LocalDate firstOfMonth = today.withDayOfMonth(1);

        BigDecimal todaySales = nz(billRepository.totalSalesOn(today));
        BigDecimal todayExpenses = nz(expenseRepository.totalBetween(today, today));
        BigDecimal todayLoanDisbursed = nz(goldLoanRepository.disbursedOn(today));
        BigDecimal todayCollections = nz(loanPaymentRepository.collectedOn(today));
        BigDecimal todayProfit = todaySales.subtract(todayExpenses);

        BigDecimal monthlyRevenue = nz(billRepository.totalSalesBetween(firstOfMonth, today));
        BigDecimal outstandingLoans = nz(goldLoanRepository.totalOutstanding());
        BigDecimal goldStockValue = nz(jewelleryItemRepository.totalStockValue());
        BigDecimal goldStockWeight = nz(jewelleryItemRepository.totalStockWeight());

        long activeLoans = goldLoanRepository.countByStatus(LoanStatus.ACTIVE);
        long overdueLoans = goldLoanRepository.countByStatus(LoanStatus.OVERDUE);
        long todayBillCount = billRepository.countByBillDate(today);
        long newCustomersThisMonth = customerRepository.countByCreatedAtAfter(firstOfMonth.atStartOfDay());

        List<DashboardResponse.RecentCustomer> recentCustomers =
                customerRepository.findTop5ByOrderByCreatedAtDesc().stream()
                        .map(c -> new DashboardResponse.RecentCustomer(c.getName(), c.getMobile()))
                        .toList();

        List<DashboardResponse.RecentBill> recentBills =
                billRepository.findTop5ByOrderByCreatedAtDesc().stream()
                        .map(b -> new DashboardResponse.RecentBill(
                                b.getInvoiceNumber(),
                                customerName(b.getCustomer()),
                                b.getGrandTotal()))
                        .toList();

        List<DashboardResponse.DueLoan> upcomingDueLoans =
                goldLoanRepository.findDueBetween(today, today.plusDays(7),
                                List.of(LoanStatus.ACTIVE, LoanStatus.OVERDUE)).stream()
                        .map(l -> new DashboardResponse.DueLoan(
                                l.getLoanNumber(),
                                customerName(l.getCustomer()),
                                l.getDueDate(),
                                l.getOutstandingPrincipal()))
                        .toList();

        List<DashboardResponse.LowStock> lowStockItems =
                jewelleryItemRepository.findLowStock().stream()
                        .map(i -> new DashboardResponse.LowStock(i.getName(), i.getSku(), i.getStockQuantity()))
                        .toList();

        List<DashboardResponse.ChartPoint> dailySales = buildDailySales(today);
        List<DashboardResponse.ChartPoint> monthlyRevenueSeries = buildMonthlyRevenueSeries();
        List<DashboardResponse.ChartPoint> collectionTrend = buildCollectionTrend(today);
        List<DashboardResponse.CategoryAmount> expenseBreakdown = buildExpenseBreakdown(firstOfMonth, today);

        return new DashboardResponse(
                todaySales,
                todayLoanDisbursed,
                todayCollections,
                todayProfit,
                monthlyRevenue,
                outstandingLoans,
                goldStockValue,
                goldStockWeight,
                activeLoans,
                overdueLoans,
                todayBillCount,
                newCustomersThisMonth,
                recentCustomers,
                recentBills,
                upcomingDueLoans,
                lowStockItems,
                dailySales,
                monthlyRevenueSeries,
                collectionTrend,
                expenseBreakdown);
    }

    private List<DashboardResponse.ChartPoint> buildDailySales(LocalDate today) {
        LocalDate start = today.minusDays(29);
        Map<LocalDate, BigDecimal> byDay = new LinkedHashMap<>();
        for (Object[] row : billRepository.dailySalesBetween(start, today)) {
            byDay.put((LocalDate) row[0], nz((BigDecimal) row[1]));
        }
        List<DashboardResponse.ChartPoint> points = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            LocalDate day = start.plusDays(i);
            points.add(new DashboardResponse.ChartPoint(
                    day.format(DAY_LABEL),
                    byDay.getOrDefault(day, BigDecimal.ZERO)));
        }
        return points;
    }

    private List<DashboardResponse.ChartPoint> buildMonthlyRevenueSeries() {
        List<DashboardResponse.ChartPoint> points = new ArrayList<>();
        YearMonth current = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            YearMonth month = current.minusMonths(i);
            BigDecimal total = nz(billRepository.totalSalesBetween(
                    month.atDay(1), month.atEndOfMonth()));
            points.add(new DashboardResponse.ChartPoint(month.format(MONTH_LABEL), total));
        }
        return points;
    }

    private List<DashboardResponse.ChartPoint> buildCollectionTrend(LocalDate today) {
        List<DashboardResponse.ChartPoint> points = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate day = today.minusDays(i);
            points.add(new DashboardResponse.ChartPoint(
                    day.format(DAY_LABEL),
                    nz(loanPaymentRepository.collectedOn(day))));
        }
        return points;
    }

    private List<DashboardResponse.CategoryAmount> buildExpenseBreakdown(LocalDate from, LocalDate to) {
        return expenseRepository.totalsByCategory(from, to).stream()
                .map(row -> new DashboardResponse.CategoryAmount(
                        (String) row[0],
                        nz((BigDecimal) row[1])))
                .toList();
    }

    private String customerName(Customer customer) {
        return customer != null ? customer.getName() : null;
    }

    private BigDecimal nz(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
