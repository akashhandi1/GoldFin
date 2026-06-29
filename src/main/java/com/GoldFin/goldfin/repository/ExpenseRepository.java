package com.GoldFin.goldfin.repository;

import com.GoldFin.goldfin.entity.Expense;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    Page<Expense> findByExpenseDateBetween(LocalDate start, LocalDate end, Pageable pageable);

    @Query("SELECT COALESCE(SUM(e.amount), 0) FROM Expense e WHERE e.expenseDate BETWEEN :start AND :end")
    BigDecimal totalBetween(@Param("start") LocalDate start, @Param("end") LocalDate end);

    @Query("SELECT e.category AS category, COALESCE(SUM(e.amount),0) AS total FROM Expense e WHERE e.expenseDate BETWEEN :start AND :end GROUP BY e.category")
    List<Object[]> totalsByCategory(@Param("start") LocalDate start, @Param("end") LocalDate end);
}
