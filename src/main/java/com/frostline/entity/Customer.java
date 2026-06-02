package com.frostline.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "customers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String businessName;

    @Enumerated(EnumType.STRING)
    private CustomerType type;  // RESTAURANT, HOTEL, SHOP, TIFFIN_SUPPLIER

    private String contactPerson;
    private String phone;
    private String email;
    private String address;
    private String city;
    private String gstin;

    @Column(precision = 12, scale = 2)
    private BigDecimal creditLimit = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal outstandingBalance = BigDecimal.ZERO;

    private boolean active = true;

    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
    private List<Order> orders;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public enum CustomerType {
        RESTAURANT, HOTEL, SHOP, TIFFIN_SUPPLIER
    }
}
