package com.GoldFin.goldfin.repository;

import com.GoldFin.goldfin.entity.LoanInstallment;
import com.GoldFin.goldfin.enums.InstallmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface LoanInstallmentRepository extends JpaRepository<LoanInstallment, Long> {
    List<LoanInstallment> findByLoanIdOrderByInstallmentNumberAsc(Long loanId);
    List<LoanInstallment> findByStatusAndDueDate(InstallmentStatus status, LocalDate dueDate);
    List<LoanInstallment> findByStatusInAndDueDateBetween(List<InstallmentStatus> statuses, LocalDate start, LocalDate end);
}
