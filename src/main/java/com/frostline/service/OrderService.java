package com.frostline.service;

import com.frostline.entity.*;
import com.frostline.repository.CustomerRepository;
import com.frostline.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final ProductService productService;

    public List<Order> getAll() {
        return orderRepository.findAll();
    }

    public List<Order> getByCustomer(Long customerId) {
        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
    }

    public List<Order> getByStatus(Order.OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    public Order getById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found: " + id));
    }

    @Transactional
    public Order placeOrder(Long customerId, List<OrderItemRequest> items, String notes, String deliveryAddress) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found: " + customerId));

        Order order = Order.builder()
                .customer(customer)
                .status(Order.OrderStatus.PENDING)
                .notes(notes)
                .deliveryAddress(deliveryAddress)
                .build();

        for (OrderItemRequest req : items) {
            Product product = productService.getById(req.productId());
            OrderItem item = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .quantityKg(req.quantityKg())
                    .unitPrice(product.getPricePerKg())
                    .build();

            order.getItems().add(item);
        }

        order.recalculateTotal();
        Order saved = orderRepository.save(order);

        // Deduct stock for each item
        for (OrderItemRequest req : items) {
            Product product = productService.getById(req.productId());
            productService.deductStock(product, req.quantityKg(), saved.getId());
        }

        return saved;
    }

    @Transactional
    public Order updateStatus(Long orderId, Order.OrderStatus newStatus) {
        Order order = getById(orderId);
        order.setStatus(newStatus);

        if (newStatus == Order.OrderStatus.DELIVERED) {
            order.setDeliveredAt(LocalDateTime.now());
        }

        if (newStatus == Order.OrderStatus.CANCELLED) {
            // Restore stock on cancellation
            for (OrderItem item : order.getItems()) {
                productService.restock(
                    item.getProduct().getId(),
                    item.getQuantityKg(),
                    "Cancelled order #" + orderId
                );
            }
        }

        return orderRepository.save(order);
    }

    public record OrderItemRequest(Long productId, java.math.BigDecimal quantityKg) {}
}
