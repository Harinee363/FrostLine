package com.frostline.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // Positive = stock added, Negative = stock deducted
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal changeQty;

    @Column(precision = 10, scale = 2)
    private BigDecimal balanceAfter;

    @Enumerated(EnumType.STRING)
    private StockChangeReason reason;

    private String notes;

    // Link to order if deducted via sale
    private Long orderId;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum StockChangeReason {
        RESTOCK, SALE, ADJUSTMENT, DAMAGED, EXPIRED
    }
}
