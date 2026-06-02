package com.frostline.repository;

import com.frostline.entity.StockLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// ── StockLog ──────────────────────────────────────────────────────────
@Repository
public interface StockLogRepository extends JpaRepository<StockLog, Long> {
    List<StockLog> findByProductIdOrderByCreatedAtDesc(Long productId);
    List<StockLog> findByReason(StockLog.StockChangeReason reason);
}
