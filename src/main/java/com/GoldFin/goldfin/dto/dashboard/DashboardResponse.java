package com.GoldFin.goldfin.dto.dashboard;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DashboardResponse(
        BigDecimal todaySales,
        BigDecimal todayLoanDisbursed,
        BigDecimal todayCollections,
        BigDecimal todayProfit,
        BigDecimal monthlyRevenue,
        BigDecimal outstandingLoans,
        BigDecimal goldStockValue,
        BigDecimal goldStockWeight,
        long activeLoans,
        long overdueLoans,
        long todayBillCount,
        long newCustomersThisMonth,
        List<RecentCustomer> recentCustomers,
        List<RecentBill> recentBills,
        List<DueLoan> upcomingDueLoans,
        List<LowStock> lowStockItems,
        List<ChartPoint> dailySales,
        List<ChartPoint> monthlyRevenueSeries,
        List<ChartPoint> collectionTrend,
        List<CategoryAmount> expenseBreakdown
) {

    public record RecentCustomer(String name, String mobile) {
    }

    public record RecentBill(String invoiceNumber, String customerName, BigDecimal amount) {
    }

    public record DueLoan(String loanNumber, String customerName, LocalDate dueDate, BigDecimal outstanding) {
    }

    public record LowStock(String name, String sku, Integer stock) {
    }

    public record ChartPoint(String label, BigDecimal value) {
    }

    public record CategoryAmount(String category, BigDecimal amount) {
    }
}
