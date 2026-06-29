package com.GoldFin.goldfin.service;

import com.GoldFin.goldfin.dto.common.PageResponse;
import com.GoldFin.goldfin.dto.customer.CustomerLedgerResponse;
import com.GoldFin.goldfin.dto.customer.CustomerRequest;
import com.GoldFin.goldfin.dto.customer.CustomerResponse;
import com.GoldFin.goldfin.entity.Bill;
import com.GoldFin.goldfin.entity.Customer;
import com.GoldFin.goldfin.entity.GoldLoan;
import com.GoldFin.goldfin.exception.DuplicateResourceException;
import com.GoldFin.goldfin.exception.ResourceNotFoundException;
import com.GoldFin.goldfin.repository.BillRepository;
import com.GoldFin.goldfin.repository.CustomerRepository;
import com.GoldFin.goldfin.repository.GoldLoanRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final BillRepository billRepository;
    private final GoldLoanRepository goldLoanRepository;
    private final AuditService auditService;

    public CustomerService(CustomerRepository customerRepository,
                           BillRepository billRepository,
                           GoldLoanRepository goldLoanRepository,
                           AuditService auditService) {
        this.customerRepository = customerRepository;
        this.billRepository = billRepository;
        this.goldLoanRepository = goldLoanRepository;
        this.auditService = auditService;
    }

    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        if (customerRepository.existsByMobile(request.mobile())) {
            throw new DuplicateResourceException("Customer already exists with mobile: " + request.mobile());
        }
        Customer customer = new Customer();
        applyRequest(customer, request);
        customer.setActive(true);
        Customer saved = customerRepository.save(customer);
        auditService.log("CREATE", "Customer", saved.getId(), "Created customer " + saved.getName());
        return toResponse(saved);
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer customer = findEntity(id);
        applyRequest(customer, request);
        Customer saved = customerRepository.save(customer);
        auditService.log("UPDATE", "Customer", saved.getId(), "Updated customer " + saved.getName());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public CustomerResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public void delete(Long id) {
        Customer customer = findEntity(id);
        customer.setActive(false);
        customerRepository.save(customer);
        auditService.log("DELETE", "Customer", customer.getId(), "Soft-deleted customer " + customer.getName());
    }

    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> search(String q, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<Customer> result = customerRepository.search(q, pageable);
        return PageResponse.of(result, this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> recent() {
        return customerRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> birthdaysToday() {
        LocalDate today = LocalDate.now();
        return customerRepository.findBirthdays(today.getMonthValue(), today.getDayOfMonth()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerLedgerResponse ledger(Long id) {
        Customer customer = findEntity(id);

        List<Bill> bills = billRepository.findByCustomerIdOrderByBillDateDesc(id);
        List<GoldLoan> loans = goldLoanRepository.findByCustomerIdOrderByLoanDateDesc(id);

        List<CustomerLedgerResponse.BillSummary> billSummaries = bills.stream()
                .map(b -> new CustomerLedgerResponse.BillSummary(
                        b.getInvoiceNumber(),
                        b.getBillDate(),
                        b.getGrandTotal(),
                        b.getBalance(),
                        b.getStatus() != null ? b.getStatus().name() : null))
                .toList();

        List<CustomerLedgerResponse.LoanSummary> loanSummaries = loans.stream()
                .map(l -> new CustomerLedgerResponse.LoanSummary(
                        l.getLoanNumber(),
                        l.getLoanDate(),
                        l.getLoanAmount(),
                        l.getOutstandingPrincipal(),
                        l.getStatus() != null ? l.getStatus().name() : null))
                .toList();

        BigDecimal totalPurchases = bills.stream()
                .map(Bill::getGrandTotal)
                .filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalOutstandingLoans = loans.stream()
                .map(GoldLoan::getOutstandingPrincipal)
                .filter(v -> v != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CustomerLedgerResponse(
                toResponse(customer),
                billSummaries,
                loanSummaries,
                totalPurchases,
                totalOutstandingLoans);
    }

    private Customer findEntity(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", id));
    }

    private void applyRequest(Customer customer, CustomerRequest request) {
        customer.setName(request.name());
        customer.setMobile(request.mobile());
        customer.setAlternateMobile(request.alternateMobile());
        customer.setEmail(request.email());
        customer.setAddress(request.address());
        customer.setAadhaar(request.aadhaar());
        customer.setPan(request.pan());
        customer.setDateOfBirth(request.dateOfBirth());
        customer.setPhotoUrl(request.photoUrl());
        customer.setIdProofUrl(request.idProofUrl());
        customer.setNotes(request.notes());
    }

    private CustomerResponse toResponse(Customer c) {
        return new CustomerResponse(
                c.getId(),
                c.getName(),
                c.getMobile(),
                c.getAlternateMobile(),
                c.getEmail(),
                c.getAddress(),
                c.getAadhaar(),
                c.getPan(),
                c.getDateOfBirth(),
                c.getPhotoUrl(),
                c.getIdProofUrl(),
                c.getNotes(),
                c.isActive(),
                c.getCreatedAt());
    }
}
