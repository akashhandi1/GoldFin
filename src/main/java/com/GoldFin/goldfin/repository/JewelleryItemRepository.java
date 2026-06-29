package com.GoldFin.goldfin.repository;

import com.GoldFin.goldfin.entity.JewelleryItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface JewelleryItemRepository extends JpaRepository<JewelleryItem, Long> {

    Optional<JewelleryItem> findBySku(String sku);

    boolean existsBySku(String sku);

    @Query("""
            SELECT i FROM JewelleryItem i
            WHERE (:q IS NULL OR LOWER(i.name) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(i.sku) LIKE LOWER(CONCAT('%', :q, '%'))
                   OR LOWER(i.barcode) LIKE LOWER(CONCAT('%', :q, '%')))
            """)
    Page<JewelleryItem> search(@Param("q") String q, Pageable pageable);

    @Query("SELECT i FROM JewelleryItem i WHERE i.stockQuantity <= i.lowStockThreshold AND i.active = true")
    List<JewelleryItem> findLowStock();

    @Query("SELECT COALESCE(SUM(i.netWeight * i.stockQuantity), 0) FROM JewelleryItem i WHERE i.active = true")
    java.math.BigDecimal totalStockWeight();

    @Query("SELECT COALESCE(SUM(i.sellingPrice * i.stockQuantity), 0) FROM JewelleryItem i WHERE i.active = true")
    java.math.BigDecimal totalStockValue();
}
