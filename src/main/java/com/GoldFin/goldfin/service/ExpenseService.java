package com.GoldFin.goldfin.service;

import com.GoldFin.goldfin.dto.common.PageResponse;
import com.GoldFin.goldfin.dto.expense.ExpenseRequest;
import com.GoldFin.goldfin.dto.expense.ExpenseResponse;
import com.GoldFin.goldfin.entity.Expense;
import com.GoldFin.goldfin.enums.PaymentMode;
import com.GoldFin.goldfin.exception.ResourceNotFoundException;
import com.GoldFin.goldfin.repository.ExpenseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final AuditService auditService;

    public ExpenseService(ExpenseRepository expenseRepository,
                          AuditService auditService) {
        this.expenseRepository = expenseRepository;
        this.auditService = auditService;
    }

    @Transactional
    public ExpenseResponse create(ExpenseRequest request) {
        Expense expense = new Expense();
        applyRequest(expense, request);
        Expense saved = expenseRepository.save(expense);
        auditService.log("CREATE", "Expense", saved.getId(),
                "Created expense " + saved.getTitle() + " (" + saved.getAmount() + ")");
        return toResponse(saved);
    }

    @Transactional
    public ExpenseResponse update(Long id, ExpenseRequest request) {
        Expense expense = findEntity(id);
        applyRequest(expense, request);
        Expense saved = expenseRepository.save(expense);
        auditService.log("UPDATE", "Expense", saved.getId(),
                "Updated expense " + saved.getTitle());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public ExpenseResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public void delete(Long id) {
        Expense expense = findEntity(id);
        expenseRepository.delete(expense);
        auditService.log("DELETE", "Expense", id, "Deleted expense " + expense.getTitle());
    }

    @Transactional(readOnly = true)
    public PageResponse<ExpenseResponse> list(LocalDate start, LocalDate end, int page, int size) {
        LocalDate from = start != null ? start : LocalDate.now().withDayOfMonth(1);
        LocalDate to = end != null ? end : LocalDate.now();
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "expenseDate"));
        Page<Expense> result = expenseRepository.findByExpenseDateBetween(from, to, pageable);
        return PageResponse.of(result, this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> summaryByCategory(LocalDate start, LocalDate end) {
        LocalDate from = start != null ? start : LocalDate.now().withDayOfMonth(1);
        LocalDate to = end != null ? end : LocalDate.now();
        return expenseRepository.totalsByCategory(from, to).stream()
                .map(row -> {
                    Map<String, Object> entry = new LinkedHashMap<>();
                    entry.put("category", row[0]);
                    entry.put("total", nz((BigDecimal) row[1]));
                    return entry;
                })
                .toList();
    }

    private Expense findEntity(Long id) {
        return expenseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Expense", "id", id));
    }

    private void applyRequest(Expense expense, ExpenseRequest request) {
        expense.setCategory(request.category());
        expense.setTitle(request.title());
        expense.setAmount(request.amount());
        expense.setExpenseDate(request.expenseDate() != null ? request.expenseDate() : LocalDate.now());
        expense.setPaymentMode(request.paymentMode() != null ? request.paymentMode() : PaymentMode.CASH);
        expense.setVendor(request.vendor());
        expense.setNotes(request.notes());
    }

    private ExpenseResponse toResponse(Expense e) {
        return new ExpenseResponse(
                e.getId(),
                e.getCategory(),
                e.getTitle(),
                e.getAmount(),
                e.getExpenseDate(),
                e.getPaymentMode(),
                e.getVendor(),
                e.getNotes(),
                e.getCreatedAt());
    }

    private BigDecimal nz(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }
}
