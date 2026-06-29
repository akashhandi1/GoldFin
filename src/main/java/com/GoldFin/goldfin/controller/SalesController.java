package com.GoldFin.goldfin.controller;

import com.GoldFin.goldfin.dto.common.PageResponse;
import com.GoldFin.goldfin.dto.sales.BillRequest;
import com.GoldFin.goldfin.dto.sales.BillResponse;
import com.GoldFin.goldfin.service.SalesService;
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
@RequestMapping("/api/sales")
@Tag(name = "Sales", description = "Sales / Billing APIs")
public class SalesController {

    private final SalesService salesService;

    public SalesController(SalesService salesService) {
        this.salesService = salesService;
    }

    @PostMapping
    @Operation(summary = "Create a new sales bill")
    public ResponseEntity<BillResponse> create(@Valid @RequestBody BillRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(salesService.create(request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a bill by id")
    public ResponseEntity<BillResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(salesService.getById(id));
    }

    @GetMapping
    @Operation(summary = "Search bills (paginated)")
    public ResponseEntity<PageResponse<BillResponse>> search(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(salesService.search(q, page, size));
    }

    @GetMapping("/customer/{customerId}")
    @Operation(summary = "Get all bills for a customer")
    public ResponseEntity<List<BillResponse>> byCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(salesService.byCustomer(customerId));
    }

    @GetMapping("/recent")
    @Operation(summary = "Get the 5 most recent bills")
    public ResponseEntity<List<BillResponse>> recent() {
        return ResponseEntity.ok(salesService.recent());
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancel a bill and restore stock")
    public ResponseEntity<BillResponse> cancel(@PathVariable Long id) {
        return ResponseEntity.ok(salesService.cancel(id));
    }

    @GetMapping("/{id}/invoice")
    @Operation(summary = "Download a bill's invoice as a PDF")
    public ResponseEntity<byte[]> invoice(@PathVariable Long id) {
        BillResponse bill = salesService.getById(id);
        byte[] pdf = salesService.invoicePdf(id);
        String fileName = "invoice-" + bill.invoiceNumber() + ".pdf";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
