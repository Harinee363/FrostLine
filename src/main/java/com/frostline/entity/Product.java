package com.frostline.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Enumerated(EnumType.STRING)
    private Category category;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerKg;

    // Stock in kg
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal stockQty = BigDecimal.ZERO;

    // Below this → low stock alert
    @Column(precision = 10, scale = 2)
    private BigDecimal reorderLevel = BigDecimal.valueOf(50);

    private String imageUrl;

    private boolean active = true;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public boolean isLowStock() {
        return stockQty.compareTo(reorderLevel) <= 0;
    }

    public enum Category {
        SEAFOOD, POULTRY, MEAT, VEGETABLES, READY_MEALS, OTHER
    }
}
