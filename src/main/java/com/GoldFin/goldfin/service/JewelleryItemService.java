package com.GoldFin.goldfin.service;

import com.GoldFin.goldfin.dto.common.PageResponse;
import com.GoldFin.goldfin.dto.inventory.JewelleryItemRequest;
import com.GoldFin.goldfin.dto.inventory.JewelleryItemResponse;
import com.GoldFin.goldfin.entity.Category;
import com.GoldFin.goldfin.entity.JewelleryItem;
import com.GoldFin.goldfin.enums.Purity;
import com.GoldFin.goldfin.exception.BadRequestException;
import com.GoldFin.goldfin.exception.DuplicateResourceException;
import com.GoldFin.goldfin.exception.ResourceNotFoundException;
import com.GoldFin.goldfin.repository.CategoryRepository;
import com.GoldFin.goldfin.repository.JewelleryItemRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

/**
 * Manages jewellery inventory items: CRUD, search, stock adjustments and summaries.
 */
@Service
public class JewelleryItemService {

    private final JewelleryItemRepository itemRepository;
    private final CategoryRepository categoryRepository;
    private final AuditService auditService;

    public JewelleryItemService(JewelleryItemRepository itemRepository,
                                CategoryRepository categoryRepository,
                                AuditService auditService) {
        this.itemRepository = itemRepository;
        this.categoryRepository = categoryRepository;
        this.auditService = auditService;
    }

    /**
     * Lightweight aggregate of current stock levels.
     */
    public record StockSummary(BigDecimal totalWeight, BigDecimal totalValue, long lowStockCount) {
    }

    @Transactional
    public JewelleryItemResponse create(JewelleryItemRequest request) {
        JewelleryItem item = new JewelleryItem();
        apply(item, request);

        String sku = request.sku();
        if (!StringUtils.hasText(sku)) {
            sku = "SKU-" + System.currentTimeMillis();
        }
        if (itemRepository.existsBySku(sku)) {
            throw new DuplicateResourceException("Jewellery item already exists with sku '" + sku + "'");
        }
        item.setSku(sku);
        item.setBarcode(StringUtils.hasText(request.barcode()) ? request.barcode() : sku);
        item.setActive(true);

        JewelleryItem saved = itemRepository.save(item);
        auditService.log("CREATE", "JewelleryItem", saved.getId(), "Created item " + saved.getName() + " (" + saved.getSku() + ")");
        return toResponse(saved);
    }

    @Transactional
    public JewelleryItemResponse update(Long id, JewelleryItemRequest request) {
        JewelleryItem item = findEntity(id);
        apply(item, request);
        if (StringUtils.hasText(request.sku()) && !request.sku().equals(item.getSku())) {
            if (itemRepository.existsBySku(request.sku())) {
                throw new DuplicateResourceException("Jewellery item already exists with sku '" + request.sku() + "'");
            }
            item.setSku(request.sku());
        }
        if (StringUtils.hasText(request.barcode())) {
            item.setBarcode(request.barcode());
        }
        JewelleryItem saved = itemRepository.save(item);
        auditService.log("UPDATE", "JewelleryItem", saved.getId(), "Updated item " + saved.getName());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public JewelleryItemResponse getById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional
    public void delete(Long id) {
        JewelleryItem item = findEntity(id);
        item.setActive(false);
        itemRepository.save(item);
        auditService.log("DELETE", "JewelleryItem", id, "Soft-deleted item " + item.getName());
    }

    @Transactional(readOnly = true)
    public PageResponse<JewelleryItemResponse> search(String q, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("name"));
        return PageResponse.of(itemRepository.search(q, pageable), this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<JewelleryItemResponse> lowStock() {
        return itemRepository.findLowStock().stream().map(this::toResponse).toList();
    }

    @Transactional
    public JewelleryItemResponse adjustStock(Long id, int delta) {
        JewelleryItem item = findEntity(id);
        int updated = (item.getStockQuantity() == null ? 0 : item.getStockQuantity()) + delta;
        if (updated < 0) {
            throw new BadRequestException("Stock quantity cannot go below zero");
        }
        item.setStockQuantity(updated);
        JewelleryItem saved = itemRepository.save(item);
        auditService.log("ADJUST_STOCK", "JewelleryItem", saved.getId(),
                "Adjusted stock by " + delta + " to " + updated);
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public StockSummary stockSummary() {
        BigDecimal totalWeight = itemRepository.totalStockWeight();
        BigDecimal totalValue = itemRepository.totalStockValue();
        long lowStockCount = itemRepository.findLowStock().size();
        return new StockSummary(
                totalWeight == null ? BigDecimal.ZERO : totalWeight,
                totalValue == null ? BigDecimal.ZERO : totalValue,
                lowStockCount);
    }

    private JewelleryItem findEntity(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("JewelleryItem", "id", id));
    }

    private void apply(JewelleryItem item, JewelleryItemRequest request) {
        item.setName(request.name());
        if (request.categoryId() != null) {
            Category category = categoryRepository.findById(request.categoryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Category", "id", request.categoryId()));
            item.setCategory(category);
        } else {
            item.setCategory(null);
        }
        if (request.purity() != null) {
            item.setPurity(request.purity());
        }
        if (request.grossWeight() != null) {
            item.setGrossWeight(request.grossWeight());
        }
        if (request.netWeight() != null) {
            item.setNetWeight(request.netWeight());
        }
        if (request.stoneWeight() != null) {
            item.setStoneWeight(request.stoneWeight());
        }
        if (request.makingCharges() != null) {
            item.setMakingCharges(request.makingCharges());
        }
        if (request.wastagePercent() != null) {
            item.setWastagePercent(request.wastagePercent());
        }
        item.setHallmarkNumber(request.hallmarkNumber());
        item.setSupplier(request.supplier());
        if (request.purchaseCost() != null) {
            item.setPurchaseCost(request.purchaseCost());
        }
        if (request.sellingPrice() != null) {
            item.setSellingPrice(request.sellingPrice());
        }
        if (request.stockQuantity() != null) {
            item.setStockQuantity(request.stockQuantity());
        }
        if (request.lowStockThreshold() != null) {
            item.setLowStockThreshold(request.lowStockThreshold());
        }
        item.setLocation(request.location());
        item.setImageUrl(request.imageUrl());
    }

    private JewelleryItemResponse toResponse(JewelleryItem item) {
        Category category = item.getCategory();
        int qty = item.getStockQuantity() == null ? 0 : item.getStockQuantity();
        int threshold = item.getLowStockThreshold() == null ? 0 : item.getLowStockThreshold();
        return new JewelleryItemResponse(
                item.getId(),
                item.getName(),
                category == null ? null : category.getId(),
                category == null ? null : category.getName(),
                item.getPurity(),
                item.getGrossWeight(),
                item.getNetWeight(),
                item.getStoneWeight(),
                item.getMakingCharges(),
                item.getWastagePercent(),
                item.getHallmarkNumber(),
                item.getSku(),
                item.getBarcode(),
                item.getQrCode(),
                item.getSupplier(),
                item.getPurchaseCost(),
                item.getSellingPrice(),
                item.getStockQuantity(),
                item.getLowStockThreshold(),
                item.getLocation(),
                item.getImageUrl(),
                qty <= threshold,
                item.isActive(),
                item.getCreatedAt());
    }
}
