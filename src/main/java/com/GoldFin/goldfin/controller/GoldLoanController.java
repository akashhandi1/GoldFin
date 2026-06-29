package com.GoldFin.goldfin.controller;

import com.GoldFin.goldfin.dto.common.PageResponse;
import com.GoldFin.goldfin.dto.loan.GoldLoanRequest;
import com.GoldFin.goldfin.dto.loan.GoldLoanResponse;
import com.GoldFin.goldfin.dto.loan.LoanAlertsResponse;
import com.GoldFin.goldfin.dto.loan.LoanPaymentRequest;
import com.GoldFin.goldfin.service.GoldLoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
@Tag(name = "Gold Loans", description = "Gold loan, installment and payment APIs")
public class GoldLoanController {

    private final GoldLoanService goldLoanService;

    public GoldLoanController(GoldLoanService goldLoanService) {
        this.goldLoanService = goldLoanService;
    }

    @PostMapping
    @Operation(summary = "Create a new gold loan with its installment schedule")
    public ResponseEntity<GoldLoanResponse> create(@Valid @RequestBody GoldLoanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(goldLoanService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a gold loan by id")
    public ResponseEntity<GoldLoanResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(goldLoanService.getById(id));
    }

    @GetMapping
    @Operation(summary = "Search gold loans (paginated)")
    public ResponseEntity<PageResponse<GoldLoanResponse>> search(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(goldLoanService.search(q, page, size));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "List all gold loans for a customer")
    public ResponseEntity<List<GoldLoanResponse>> byCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(goldLoanService.byCustomer(customerId));
    }

    @PostMapping("/{id}/payments")
    @Operation(summary = "Record a payment against a gold loan")
    public ResponseEntity<GoldLoanResponse> receivePayment(@PathVariable Long id,
                                                           @Valid @RequestBody LoanPaymentRequest request) {
        return ResponseEntity.ok(goldLoanService.receivePayment(id, request));
    }

    @PostMapping("/{id}/release")
    @Operation(summary = "Release the pledged gold once the loan is settled")
    public ResponseEntity<GoldLoanResponse> release(@PathVariable Long id) {
        return ResponseEntity.ok(goldLoanService.releaseGold(id));
    }

    @GetMapping("/alerts")
    @Operation(summary = "Get loans grouped by due-date proximity (today, tomorrow, overdue, upcoming)")
    public ResponseEntity<LoanAlertsResponse> alerts() {
        return ResponseEntity.ok(goldLoanService.alerts());
    }

    @GetMapping("/{id}/payments/{paymentId}/receipt")
    @Operation(summary = "Download a payment receipt as PDF")
    public ResponseEntity<byte[]> receipt(@PathVariable Long id, @PathVariable Long paymentId) {
        byte[] pdf = goldLoanService.receiptPdf(id, paymentId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"loan-" + id + "-receipt-" + paymentId + ".pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
