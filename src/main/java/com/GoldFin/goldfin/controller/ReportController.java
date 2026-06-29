package com.GoldFin.goldfin.controller;

import com.GoldFin.goldfin.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Reports", description = "Business reporting APIs")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/sales")
    @Operation(summary = "Sales report for a date range")
    public ResponseEntity<Map<String, Object>> sales(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(reportService.salesReport(start, end));
    }

    @GetMapping("/collection")
    @Operation(summary = "Loan collection report for a date range")
    public ResponseEntity<Map<String, Object>> collection(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(reportService.collectionReport(start, end));
    }

    @GetMapping("/expense")
    @Operation(summary = "Expense report for a date range")
    public ResponseEntity<Map<String, Object>> expense(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(reportService.expenseReport(start, end));
    }

    @GetMapping("/gst")
    @Operation(summary = "GST report for a date range")
    public ResponseEntity<Map<String, Object>> gst(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(reportService.gstReport(start, end));
    }

    @GetMapping("/profit")
    @Operation(summary = "Profit report for a date range")
    public ResponseEntity<Map<String, Object>> profit(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        return ResponseEntity.ok(reportService.profitReport(start, end));
    }

    @GetMapping("/outstanding")
    @Operation(summary = "Outstanding loans report")
    public ResponseEntity<Map<String, Object>> outstanding() {
        return ResponseEntity.ok(reportService.outstandingReport());
    }
}
