package com.GoldFin.goldfin.repository;

import com.GoldFin.goldfin.entity.GoldLoan;
import com.GoldFin.goldfin.enums.LoanStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface GoldLoanRepository extends JpaRepository<GoldLoan, Long> {

    @Query("""
            SELECT l FROM GoldLoan l
            WHERE (:q IS NULL OR LOWER(l.loanNumber) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(l.customer.name) LIKE LOWER(CONCAT('%', :q, '%')))
            """)
    Page<GoldLoan> search(@Param("q") String q, Pageable pageable);

    List<GoldLoan> findByCustomerIdOrderByLoanDateDesc(Long customerId);

    List<GoldLoan> findByStatusAndDueDate(LoanStatus status, LocalDate dueDate);

    @Query("SELECT l FROM GoldLoan l WHERE l.status IN :statuses AND l.dueDate < :today")
    List<GoldLoan> findOverdue(@Param("today") LocalDate today, @Param("statuses") List<LoanStatus> statuses);

    @Query("SELECT l FROM GoldLoan l WHERE l.status IN :statuses AND l.dueDate BETWEEN :start AND :end")
    List<GoldLoan> findDueBetween(@Param("start") LocalDate start, @Param("end") LocalDate end, @Param("statuses") List<LoanStatus> statuses);

    long countByStatus(LoanStatus status);

    @Query("SELECT COALESCE(SUM(l.outstandingPrincipal), 0) FROM GoldLoan l WHERE l.status IN (com.GoldFin.goldfin.enums.LoanStatus.ACTIVE, com.GoldFin.goldfin.enums.LoanStatus.OVERDUE)")
    BigDecimal totalOutstanding();

    @Query("SELECT COALESCE(SUM(l.loanAmount), 0) FROM GoldLoan l WHERE l.loanDate = :date")
    BigDecimal disbursedOn(@Param("date") LocalDate date);
}
