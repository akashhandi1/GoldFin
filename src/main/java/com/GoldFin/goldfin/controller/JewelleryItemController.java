package com.GoldFin.goldfin.controller;

import com.GoldFin.goldfin.dto.common.PageResponse;
import com.GoldFin.goldfin.dto.inventory.JewelleryItemRequest;
import com.GoldFin.goldfin.dto.inventory.JewelleryItemResponse;
import com.GoldFin.goldfin.service.JewelleryItemService;
import com.GoldFin.goldfin.service.JewelleryItemService.StockSummary;
import com.GoldFin.goldfin.util.CodeGenerator;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@Tag(name = "Inventory", description = "Jewellery item inventory management")
public class JewelleryItemController {

    private final JewelleryItemService itemService;
    private final CodeGenerator codeGenerator;

    public JewelleryItemController(JewelleryItemService itemService, CodeGenerator codeGenerator) {
        this.itemService = itemService;
        this.codeGenerator = codeGenerator;
    }

    @PostMapping
    @Operation(summary = "Create a new jewellery item")
    public ResponseEntity<JewelleryItemResponse> create(@Valid @RequestBody JewelleryItemRequest request) {
        return ResponseEntity.ok(itemService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing jewellery item")
    public ResponseEntity<JewelleryItemResponse> update(@PathVariable Long id,
                                                        @Valid @RequestBody JewelleryItemRequest request) {
        return ResponseEntity.ok(itemService.update(id, request));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a jewellery item by id")
    public ResponseEntity<JewelleryItemResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(itemService.getById(id));
    }

    @GetMapping
    @Operation(summary = "Search jewellery items (paged)")
    public ResponseEntity<PageResponse<JewelleryItemResponse>> search(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(itemService.search(q, page, size));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete a jewellery item")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        itemService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/low-stock")
    @Operation(summary = "List items at or below their low-stock threshold")
    public ResponseEntity<List<JewelleryItemResponse>> lowStock() {
        return ResponseEntity.ok(itemService.lowStock());
    }

    @GetMapping("/summary")
    @Operation(summary = "Get aggregate stock summary (weight, value, low-stock count)")
    public ResponseEntity<StockSummary> summary() {
        return ResponseEntity.ok(itemService.stockSummary());
    }

    @PatchMapping("/{id}/stock")
    @Operation(summary = "Adjust an item's stock quantity by a delta")
    public ResponseEntity<JewelleryItemResponse> adjustStock(@PathVariable Long id,
                                                             @RequestParam int delta) {
        return ResponseEntity.ok(itemService.adjustStock(id, delta));
    }

    @GetMapping("/{id}/qrcode")
    @Operation(summary = "Generate a QR-code PNG for an item's SKU")
    public ResponseEntity<byte[]> qrCode(@PathVariable Long id) {
        JewelleryItemResponse item = itemService.getById(id);
        byte[] png = codeGenerator.qrCodePng(item.sku(), 250);
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(png);
    }

    @GetMapping("/{id}/barcode")
    @Operation(summary = "Generate a barcode PNG for an item")
    public ResponseEntity<byte[]> barcode(@PathVariable Long id) {
        JewelleryItemResponse item = itemService.getById(id);
        String content = item.barcode() != null ? item.barcode() : item.sku();
        byte[] png = codeGenerator.barcodePng(content, 300, 100);
        return ResponseEntity.ok().contentType(MediaType.IMAGE_PNG).body(png);
    }
}
