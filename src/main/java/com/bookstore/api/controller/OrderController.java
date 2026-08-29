package com.bookstore.api.controller;

import com.bookstore.api.entity.Order;
import com.bookstore.api.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository orderRepository;

    private static final Set<String> VALID_STATUSES = Set.of(
            "PLACED",
            "CONFIRMED",
            "SHIPPED",
            "DELIVERED",
            "CANCELLED"
    );

    public OrderController(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    // CUSTOMER: Place a new order
    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Order> createOrder(@RequestBody Order order) {

        order.setOrderDate(LocalDateTime.now());

        if (order.getStatus() == null || order.getStatus().isBlank()) {
            order.setStatus("PLACED");
        } else {
            String status = order.getStatus().toUpperCase();

            if (!VALID_STATUSES.contains(status)) {
                return ResponseEntity.badRequest().build();
            }

            order.setStatus(status);
        }

        if (order.getTotalAmount() == null) {
            order.setTotalAmount(BigDecimal.ZERO);
        }

        Order savedOrder = orderRepository.save(order);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedOrder);
    }

    // ADMIN: Get all orders
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Order>> getAllOrders() {
        return ResponseEntity.ok(orderRepository.findAll());
    }

    // ADMIN: Get order by ID
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {

        return orderRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // CUSTOMER: Get orders by customer email
    @GetMapping("/customer/{email}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<Order>> getCustomerOrders(
            @PathVariable String email) {

        return ResponseEntity.ok(
                orderRepository.findByCustomerEmail(email)
        );
    }

    // ADMIN: Update order status
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        String normalizedStatus = status.toUpperCase();

        if (!VALID_STATUSES.contains(normalizedStatus)) {
            return ResponseEntity
                    .badRequest()
                    .body("Invalid status. Allowed values: "
                            + VALID_STATUSES);
        }

        return orderRepository.findById(id)
                .map(order -> {
                    order.setStatus(normalizedStatus);

                    return ResponseEntity.ok(
                            orderRepository.save(order)
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // ADMIN: Delete order
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {

        if (!orderRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        orderRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}