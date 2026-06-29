package com.GoldFin.goldfin.repository;

import com.GoldFin.goldfin.entity.LoanPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface LoanPaymentRepository extends JpaRepository<LoanPayment, Long> {

    List<LoanPayment> findByLoanIdOrderByPaymentDateDesc(Long loanId);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM LoanPayment p WHERE p.paymentDate = :date")
    BigDecimal collectedOn(@Param("date") LocalDate date);

    @Query("SELECT COALESCE(SUM(p.amount), 0) FROM LoanPayment p WHERE p.paymentDate BETWEEN :start AND :end")
    BigDecimal collectedBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT COALESCE(SUM(p.interestComponent), 0) FROM LoanPayment p WHERE p.paymentDate BETWEEN :start AND :end")
    BigDecimal interestEarnedBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);
}
