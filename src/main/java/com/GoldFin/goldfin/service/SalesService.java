package com.GoldFin.goldfin.service;

import com.GoldFin.goldfin.dto.common.PageResponse;
import com.GoldFin.goldfin.dto.sales.BillItemRequest;
import com.GoldFin.goldfin.dto.sales.BillItemResponse;
import com.GoldFin.goldfin.dto.sales.BillRequest;
import com.GoldFin.goldfin.dto.sales.BillResponse;
import com.GoldFin.goldfin.entity.Bill;
import com.GoldFin.goldfin.entity.BillItem;
import com.GoldFin.goldfin.entity.Customer;
import com.GoldFin.goldfin.entity.JewelleryItem;
import com.GoldFin.goldfin.enums.BillStatus;
import com.GoldFin.goldfin.enums.PaymentMode;
import com.GoldFin.goldfin.enums.Purity;
import com.GoldFin.goldfin.exception.BadRequestException;
import com.GoldFin.goldfin.exception.ResourceNotFoundException;
import com.GoldFin.goldfin.repository.BillRepository;
import com.GoldFin.goldfin.repository.CustomerRepository;
import com.GoldFin.goldfin.repository.JewelleryItemRepository;
import com.GoldFin.goldfin.util.PdfService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Core business logic for the Sales / Billing module: bill creation with
 * money calculations, stock decrement, retrieval, search and invoice PDF.
 */
@Service
public class SalesService {

    private static final DateTimeFormatter INVOICE_DATE = DateTimeFormatter.ofPattern("yyyyMMdd");

    private final BillRepository billRepository;
    private final CustomerRepository customerRepository;
    private final JewelleryItemRepository jewelleryItemRepository;
    private final PdfService pdfService;
    private final AuditService auditService;

    public SalesService(BillRepository billRepository,
                        CustomerRepository customerRepository,
                        JewelleryItemRepository jewelleryItemRepository,
                        PdfService pdfService,
                        AuditService auditService) {
        this.billRepository = billRepository;
        this.customerRepository = customerRepository;
        this.jewelleryItemRepository = jewelleryItemRepository;
        this.pdfService = pdfService;
        this.auditService = auditService;
    }

    @Transactional
    public BillResponse create(BillRequest request) {
        Bill bill = new Bill();

        if (request.customerId() != null) {
            Customer customer = customerRepository.findById(request.customerId())
                    .orElseThrow(() -> new ResourceNotFoundException("Customer", "id", request.customerId()));
            bill.setCustomer(customer);
        }

        bill.setBillDate(request.billDate() != null ? request.billDate() : LocalDate.now());
        bill.setGoldRatePerGram(zeroIfNull(request.goldRatePerGram()));
        bill.setDiscount(zeroIfNull(request.discount()));
        bill.setGstPercent(zeroIfNull(request.gstPercent()));
        bill.setOldGoldValue(zeroIfNull(request.oldGoldValue()));
        bill.setPaidAmount(zeroIfNull(request.paidAmount()));
        bill.setPaymentMode(request.paymentMode() != null ? request.paymentMode() : PaymentMode.CASH);
        bill.setNotes(request.notes());
        bill.setInvoiceNumber(generateInvoiceNumber(bill.getBillDate()));

        BigDecimal subTotal = BigDecimal.ZERO;
        BigDecimal makingChargesTotal = BigDecimal.ZERO;

        for (BillItemRequest itemRequest : request.items()) {
            BillItem item = new BillItem();
            item.setDescription(itemRequest.description());
            item.setPurity(itemRequest.purity() != null ? itemRequest.purity() : Purity.K22);

            BigDecimal weight = zeroIfNull(itemRequest.weight());
            BigDecimal ratePerGram = zeroIfNull(itemRequest.ratePerGram());
            BigDecimal makingCharges = zeroIfNull(itemRequest.makingCharges());
            int quantity = itemRequest.quantity() != null ? itemRequest.quantity() : 1;

            item.setWeight(weight);
            item.setRatePerGram(ratePerGram);
            item.setMakingCharges(makingCharges);
            item.setQuantity(quantity);

            BigDecimal qty = BigDecimal.valueOf(quantity);
            BigDecimal lineMetalValue = weight.multiply(ratePerGram);
            BigDecimal lineTotal = lineMetalValue.add(makingCharges).multiply(qty)
                    .setScale(2, RoundingMode.HALF_UP);
            item.setLineTotal(lineTotal);

            subTotal = subTotal.add(lineMetalValue.multiply(qty));
            makingChargesTotal = makingChargesTotal.add(makingCharges.multiply(qty));

            if (itemRequest.jewelleryItemId() != null) {
                JewelleryItem jewelleryItem = jewelleryItemRepository.findById(itemRequest.jewelleryItemId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "JewelleryItem", "id", itemRequest.jewelleryItemId()));
                item.setJewelleryItem(jewelleryItem);
                decrementStock(jewelleryItem, quantity);
            }

            bill.addItem(item);
        }

        subTotal = subTotal.setScale(2, RoundingMode.HALF_UP);
        makingChargesTotal = makingChargesTotal.setScale(2, RoundingMode.HALF_UP);
        bill.setSubTotal(subTotal);
        bill.setMakingChargesTotal(makingChargesTotal);

        BigDecimal taxableBase = subTotal.add(makingChargesTotal)
                .subtract(bill.getDiscount())
                .subtract(bill.getOldGoldValue());

        BigDecimal gstAmount = taxableBase.multiply(bill.getGstPercent())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        bill.setGstAmount(gstAmount);

        BigDecimal grandTotal = taxableBase.add(gstAmount).setScale(2, RoundingMode.HALF_UP);
        bill.setGrandTotal(grandTotal);

        BigDecimal balance = grandTotal.subtract(bill.getPaidAmount()).setScale(2, RoundingMode.HALF_UP);
        bill.setBalance(balance);

        bill.setStatus(resolveStatus(balance, bill.getPaidAmount()));

        Bill saved = billRepository.save(bill);
        auditService.log("CREATE", "Bill", saved.getId(),
                "Created bill " + saved.getInvoiceNumber() + " total " + saved.getGrandTotal());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public BillResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<BillResponse> search(String q, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "billDate"));
        Page<Bill> result = billRepository.search(q, pageable);
        return PageResponse.of(result, this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<BillResponse> byCustomer(Long customerId) {
        return billRepository.findByCustomerIdOrderByBillDateDesc(customerId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BillResponse> recent() {
        return billRepository.findTop5ByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public BillResponse cancel(Long id) {
        Bill bill = findEntity(id);
        if (bill.getStatus() == BillStatus.CANCELLED) {
            throw new BadRequestException("Bill is already cancelled: " + bill.getInvoiceNumber());
        }
        for (BillItem item : bill.getItems()) {
            JewelleryItem jewelleryItem = item.getJewelleryItem();
            if (jewelleryItem != null) {
                int current = jewelleryItem.getStockQuantity() != null ? jewelleryItem.getStockQuantity() : 0;
                int qty = item.getQuantity() != null ? item.getQuantity() : 0;
                jewelleryItem.setStockQuantity(current + qty);
                jewelleryItemRepository.save(jewelleryItem);
            }
        }
        bill.setStatus(BillStatus.CANCELLED);
        Bill saved = billRepository.save(bill);
        auditService.log("CANCEL", "Bill", saved.getId(), "Cancelled bill " + saved.getInvoiceNumber());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public byte[] invoicePdf(Long id) {
        Bill bill = findEntity(id);
        return pdfService.generateInvoice(bill);
    }

    private void decrementStock(JewelleryItem jewelleryItem, int quantity) {
        int current = jewelleryItem.getStockQuantity() != null ? jewelleryItem.getStockQuantity() : 0;
        int updated = Math.max(0, current - quantity);
        jewelleryItem.setStockQuantity(updated);
        jewelleryItemRepository.save(jewelleryItem);
    }

    private BillStatus resolveStatus(BigDecimal balance, BigDecimal paidAmount) {
        if (balance.compareTo(BigDecimal.ZERO) <= 0) {
            return BillStatus.PAID;
        }
        if (paidAmount.compareTo(BigDecimal.ZERO) > 0) {
            return BillStatus.PARTIALLY_PAID;
        }
        return BillStatus.PENDING;
    }

    private String generateInvoiceNumber(LocalDate billDate) {
        String suffix = String.valueOf(System.currentTimeMillis());
        suffix = suffix.substring(Math.max(0, suffix.length() - 5));
        return "INV-" + billDate.format(INVOICE_DATE) + "-" + suffix;
    }

    private BigDecimal zeroIfNull(BigDecimal value) {
        return value != null ? value : BigDecimal.ZERO;
    }

    private Bill findEntity(Long id) {
        return billRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bill", "id", id));
    }

    private BillResponse toResponse(Bill bill) {
        Customer customer = bill.getCustomer();
        List<BillItemResponse> items = bill.getItems().stream()
                .map(this::toItemResponse)
                .toList();
        return new BillResponse(
                bill.getId(),
                bill.getInvoiceNumber(),
                customer != null ? customer.getId() : null,
                customer != null ? customer.getName() : null,
                bill.getBillDate(),
                bill.getGoldRatePerGram(),
                bill.getSubTotal(),
                bill.getMakingChargesTotal(),
                bill.getDiscount(),
                bill.getGstPercent(),
                bill.getGstAmount(),
                bill.getOldGoldValue(),
                bill.getGrandTotal(),
                bill.getPaidAmount(),
                bill.getBalance(),
                bill.getPaymentMode(),
                bill.getStatus(),
                bill.getNotes(),
                items,
                bill.getCreatedAt());
    }

    private BillItemResponse toItemResponse(BillItem item) {
        JewelleryItem jewelleryItem = item.getJewelleryItem();
        return new BillItemResponse(
                item.getId(),
                jewelleryItem != null ? jewelleryItem.getId() : null,
                item.getDescription(),
                item.getPurity(),
                item.getWeight(),
                item.getRatePerGram(),
                item.getMakingCharges(),
                item.getQuantity(),
                item.getLineTotal());
    }
}
