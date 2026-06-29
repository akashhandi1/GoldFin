package com.GoldFin.goldfin.entity;

import com.GoldFin.goldfin.enums.Purity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "jewellery_items", indexes = {
        @Index(name = "idx_item_sku", columnList = "sku", unique = true),
        @Index(name = "idx_item_name", columnList = "name")
})
public class JewelleryItem extends BaseEntity {

    @Column(nullable = false, length = 150)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private Purity purity = Purity.K22;

    @Column(name = "gross_weight", precision = 12, scale = 3)
    private BigDecimal grossWeight = BigDecimal.ZERO;

    @Column(name = "net_weight", precision = 12, scale = 3)
    private BigDecimal netWeight = BigDecimal.ZERO;

    @Column(name = "stone_weight", precision = 12, scale = 3)
    private BigDecimal stoneWeight = BigDecimal.ZERO;

    @Column(name = "making_charges", precision = 12, scale = 2)
    private BigDecimal makingCharges = BigDecimal.ZERO;

    @Column(name = "wastage_percent", precision = 6, scale = 2)
    private BigDecimal wastagePercent = BigDecimal.ZERO;

    @Column(name = "hallmark_number", length = 60)
    private String hallmarkNumber;

    @Column(unique = true, length = 60)
    private String sku;

    @Column(length = 120)
    private String barcode;

    @Column(name = "qr_code", length = 120)
    private String qrCode;

    @Column(length = 120)
    private String supplier;

    @Column(name = "purchase_cost", precision = 14, scale = 2)
    private BigDecimal purchaseCost = BigDecimal.ZERO;

    @Column(name = "selling_price", precision = 14, scale = 2)
    private BigDecimal sellingPrice = BigDecimal.ZERO;

    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity = 0;

    @Column(name = "low_stock_threshold", nullable = false)
    private Integer lowStockThreshold = 2;

    @Column(length = 100)
    private String location;

    @Column(name = "image_url", length = 255)
    private String imageUrl;

    @Column(nullable = false)
    private boolean active = true;
}
