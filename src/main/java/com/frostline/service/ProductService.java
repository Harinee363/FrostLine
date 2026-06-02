package com.frostline.service;

import com.frostline.entity.Product;
import com.frostline.entity.StockLog;
import com.frostline.repository.ProductRepository;
import com.frostline.repository.StockLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final StockLogRepository stockLogRepository;

    public List<Product> getAllActive() {
        return productRepository.findByActiveTrue();
    }

    public List<Product> getByCategory(Product.Category category) {
        return productRepository.findByCategory(category);
    }

    public List<Product> search(String name) {
        return productRepository.findByNameContainingIgnoreCaseAndActiveTrue(name);
    }

    public List<Product> getLowStock() {
        return productRepository.findLowStockProducts();
    }

    public Product getById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));
    }

    @Transactional
    public Product create(Product product) {
        return productRepository.save(product);
    }

    @Transactional
    public Product update(Long id, Product updated) {
        Product product = getById(id);
        product.setName(updated.getName());
        product.setDescription(updated.getDescription());
        product.setCategory(updated.getCategory());
        product.setPricePerKg(updated.getPricePerKg());
        product.setReorderLevel(updated.getReorderLevel());
        product.setImageUrl(updated.getImageUrl());
        product.setActive(updated.isActive());
        return productRepository.save(product);
    }

    @Transactional
    public void restock(Long productId, BigDecimal qty, String notes) {
        Product product = getById(productId);
        product.setStockQty(product.getStockQty().add(qty));
        productRepository.save(product);

        StockLog log = StockLog.builder()
                .product(product)
                .changeQty(qty)
                .balanceAfter(product.getStockQty())
                .reason(StockLog.StockChangeReason.RESTOCK)
                .notes(notes)
                .build();
        stockLogRepository.save(log);
    }

    @Transactional
    public void deductStock(Product product, BigDecimal qty, Long orderId) {
        if (product.getStockQty().compareTo(qty) < 0) {
            throw new RuntimeException("Insufficient stock for: " + product.getName());
        }
        product.setStockQty(product.getStockQty().subtract(qty));
        productRepository.save(product);

        StockLog log = StockLog.builder()
                .product(product)
                .changeQty(qty.negate())
                .balanceAfter(product.getStockQty())
                .reason(StockLog.StockChangeReason.SALE)
                .orderId(orderId)
                .build();
        stockLogRepository.save(log);
    }

    public void delete(Long id) {
        Product product = getById(id);
        product.setActive(false);  // Soft delete
        productRepository.save(product);
    }
}
