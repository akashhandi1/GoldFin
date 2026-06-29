package com.GoldFin.goldfin.controller;

import com.GoldFin.goldfin.dto.common.PageResponse;
import com.GoldFin.goldfin.dto.customer.CustomerLedgerResponse;
import com.GoldFin.goldfin.dto.customer.CustomerRequest;
import com.GoldFin.goldfin.dto.customer.CustomerResponse;
import com.GoldFin.goldfin.service.CustomerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@Tag(name = "Customers", description = "Customer management APIs")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    @Operation(summary = "Create a new customer")
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing customer")
    public ResponseEntity<CustomerResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody CustomerRequest request) {
        return ResponseEntity.ok(customerService.update(id, request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a customer by id")
    public ResponseEntity<CustomerResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getById(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete a customer")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        customerService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    @Operation(summary = "Search customers (paginated)")
    public ResponseEntity<PageResponse<CustomerResponse>> search(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(customerService.search(q, page, size));
    }

    @GetMapping("/recent")
    @Operation(summary = "Get the 5 most recently created customers")
    public ResponseEntity<List<CustomerResponse>> recent() {
        return ResponseEntity.ok(customerService.recent());
    }

    @GetMapping("/birthdays")
    @Operation(summary = "Get customers whose birthday is today")
    public ResponseEntity<List<CustomerResponse>> birthdays() {
        return ResponseEntity.ok(customerService.birthdaysToday());
    }

    @GetMapping("/{id}/ledger")
    @Operation(summary = "Get a customer's ledger (bills and gold loans)")
    public ResponseEntity<CustomerLedgerResponse> ledger(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.ledger(id));
    }
}
