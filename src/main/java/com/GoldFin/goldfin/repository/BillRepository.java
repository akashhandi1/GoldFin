package com.GoldFin.goldfin.repository;

import com.GoldFin.goldfin.entity.Bill;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface BillRepository extends JpaRepository<Bill, Long> {

    @Query("""
            SELECT b FROM Bill b
            WHERE (:q IS NULL OR LOWER(b.invoiceNumber) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(b.customer.name) LIKE LOWER(CONCAT('%', :q, '%')))
            """)
    Page<Bill> search(@Param("q") String q, Pageable pageable);

    List<Bill> findByCustomerIdOrderByBillDateDesc(Long customerId);

    List<Bill> findTop5ByOrderByCreatedAtDesc();

    @Query("SELECT COALESCE(SUM(b.grandTotal), 0) FROM Bill b WHERE b.billDate = :date AND b.status <> com.GoldFin.goldfin.enums.BillStatus.CANCELLED")
    BigDecimal totalSalesOn(@Param("date") LocalDate date);

    @Query("SELECT COALESCE(SUM(b.grandTotal), 0) FROM Bill b WHERE b.billDate BETWEEN :start AND :end AND b.status <> com.GoldFin.goldfin.enums.BillStatus.CANCELLED")
    BigDecimal totalSalesBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT COALESCE(SUM(b.gstAmount), 0) FROM Bill b WHERE b.billDate BETWEEN :start AND :end")
    BigDecimal totalGstBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);

    long countByBillDate(LocalDate date);

    @Query("SELECT b.billDate AS day, COALESCE(SUM(b.grandTotal),0) AS total FROM Bill b WHERE b.billDate BETWEEN :start AND :end GROUP BY b.billDate ORDER BY b.billDate")
    List<Object[]> dailySalesBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);
}
