package com.frostline.controller;

import com.frostline.entity.Order;
import com.frostline.entity.Product;
import com.frostline.service.OrderService;
import com.frostline.service.ProductService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

// ── Product Controller ────────────────────────────────────────────────
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
class ProductController {

    private final ProductService productService;

    @GetMapping
    public List<Product> getAll(@RequestParam(required = false) String category,
                                @RequestParam(required = false) String search) {
        if (search != null) return productService.search(search);
        if (category != null) return productService.getByCategory(Product.Category.valueOf(category));
        return productService.getAllActive();
    }

    @GetMapping("/{id}")
    public Product getById(@PathVariable Long id) {
        return productService.getById(id);
    }

    @GetMapping("/low-stock")
    @PreAuthorize("hasRole('ADMIN')")
    public List<Product> getLowStock() {
        return productService.getLowStock();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Product> create(@RequestBody Product product) {
        return ResponseEntity.ok(productService.create(product));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Product> update(@PathVariable Long id, @RequestBody Product product) {
        return ResponseEntity.ok(productService.update(id, product));
    }

    @PostMapping("/{id}/restock")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> restock(@PathVariable Long id,
                                          @RequestParam BigDecimal qty,
                                          @RequestParam(required = false) String notes) {
        productService.restock(id, qty, notes);
        return ResponseEntity.ok("Stock updated");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.ok("Product deactivated");
    }
}

// ── Order Controller ──────────────────────────────────────────────────
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
class OrderController {

    private final OrderService orderService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Order> getAll(@RequestParam(required = false) String status) {
        if (status != null) return orderService.getByStatus(Order.OrderStatus.valueOf(status));
        return orderService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Order> getById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getById(id));
    }

    @GetMapping("/my-orders/{customerId}")
    public List<Order> getMyOrders(@PathVariable Long customerId) {
        return orderService.getByCustomer(customerId);
    }

    @PostMapping
    public ResponseEntity<Order> placeOrder(@Valid @RequestBody PlaceOrderRequest req) {
        Order order = orderService.placeOrder(
                req.getCustomerId(),
                req.getItems().stream()
                    .map(i -> new OrderService.OrderItemRequest(i.getProductId(), i.getQuantityKg()))
                    .toList(),
                req.getNotes(),
                req.getDeliveryAddress()
        );
        return ResponseEntity.ok(order);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Order> updateStatus(@PathVariable Long id,
                                              @RequestParam String status) {
        return ResponseEntity.ok(orderService.updateStatus(id, Order.OrderStatus.valueOf(status)));
    }

    // ── DTOs ──────────────────────────────────────────────────────────
    @Data
    static class PlaceOrderRequest {
        @NotNull private Long customerId;
        private List<OrderItemDto> items;
        private String notes;
        private String deliveryAddress;
    }

    @Data
    static class OrderItemDto {
        @NotNull private Long productId;
        @Positive private BigDecimal quantityKg;
    }
}
