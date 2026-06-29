package com.GoldFin.goldfin.entity;

import com.GoldFin.goldfin.enums.Purity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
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
@Table(name = "bill_items")
public class BillItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bill_id", nullable = false)
    private Bill bill;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "jewellery_item_id")
    private JewelleryItem jewelleryItem;

    @Column(nullable = false, length = 200)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(length = 12)
    private Purity purity = Purity.K22;

    @Column(precision = 12, scale = 3)
    private BigDecimal weight = BigDecimal.ZERO;

    @Column(name = "rate_per_gram", precision = 12, scale = 2)
    private BigDecimal ratePerGram = BigDecimal.ZERO;

    @Column(name = "making_charges", precision = 12, scale = 2)
    private BigDecimal makingCharges = BigDecimal.ZERO;

    @Column(nullable = false)
    private Integer quantity = 1;

    @Column(name = "line_total", precision = 14, scale = 2)
    private BigDecimal lineTotal = BigDecimal.ZERO;
}
