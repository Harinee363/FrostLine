package com.frostline.repository;

import com.frostline.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

// ── Product ───────────────────────────────────────────────────────────
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByActiveTrue();
    List<Product> findByCategory(Product.Category category);
    List<Product> findByNameContainingIgnoreCaseAndActiveTrue(String name);

    // Products where stock is at or below reorder level
    @Query("SELECT p FROM Product p WHERE p.stockQty <= p.reorderLevel AND p.active = true")
    List<Product> findLowStockProducts();
}
