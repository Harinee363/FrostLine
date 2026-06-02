package com.frostline.repository;

import com.frostline.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// ── Customer ──────────────────────────────────────────────────────────
@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findByActiveTrue();
    List<Customer> findByType(Customer.CustomerType type);
    List<Customer> findByBusinessNameContainingIgnoreCase(String name);
}
