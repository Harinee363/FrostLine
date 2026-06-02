package com.frostline.repository;

import com.frostline.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

// ── OrderItem ─────────────────────────────────────────────────────────
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrderId(Long orderId);

    @Query("SELECT oi.product.id, SUM(oi.quantityKg) as totalKg FROM OrderItem oi " +
           "JOIN oi.order o WHERE o.createdAt BETWEEN :from AND :to GROUP BY oi.product.id ORDER BY totalKg DESC")
    List<Object[]> findTopProductsByDateRange(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);
}
