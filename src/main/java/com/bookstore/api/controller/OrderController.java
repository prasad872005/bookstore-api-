package com.bookstore.api.controller;

import com.bookstore.api.dto.CreateOrderRequest;
import com.bookstore.api.dto.OrderItemRequest;
import com.bookstore.api.entity.Book;
import com.bookstore.api.entity.Order;
import com.bookstore.api.entity.OrderItem;
import com.bookstore.api.repository.BookRepository;
import com.bookstore.api.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderRepository orderRepository;
    private final BookRepository bookRepository;

    public OrderController(
            OrderRepository orderRepository,
            BookRepository bookRepository) {

        this.orderRepository = orderRepository;
        this.bookRepository = bookRepository;
    }

    // =========================
    // CUSTOMER - PLACE ORDER
    // =========================

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<?> createOrder(
            @RequestBody CreateOrderRequest request) {

        if (request.getCustomerEmail() == null ||
                request.getCustomerEmail().isBlank()) {

            return ResponseEntity
                    .badRequest()
                    .body("Customer email is required");
        }

        if (request.getItems() == null ||
                request.getItems().isEmpty()) {

            return ResponseEntity
                    .badRequest()
                    .body("Order must contain at least one book");
        }

        Order order = new Order();

        order.setCustomerEmail(request.getCustomerEmail());
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("PLACED");
        order.setTotalAmount(BigDecimal.ZERO);

        BigDecimal orderTotal = BigDecimal.ZERO;

        for (OrderItemRequest itemRequest : request.getItems()) {

            if (itemRequest.getBookId() == null) {

                return ResponseEntity
                        .badRequest()
                        .body("Book ID is required");
            }

            if (itemRequest.getQuantity() == null ||
                    itemRequest.getQuantity() <= 0) {

                return ResponseEntity
                        .badRequest()
                        .body("Quantity must be greater than zero");
            }

            Book book = bookRepository
                    .findById(itemRequest.getBookId())
                    .orElse(null);

            if (book == null) {

                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body("Book not found with ID: "
                                + itemRequest.getBookId());
            }

            if (book.getStockQuantity() <
                    itemRequest.getQuantity()) {

                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body("Insufficient stock for book: "
                                + book.getTitle());
            }

            BigDecimal itemPrice = book.getPrice();

            BigDecimal itemTotal = itemPrice.multiply(
                    BigDecimal.valueOf(itemRequest.getQuantity())
            );

            OrderItem orderItem = new OrderItem();

            orderItem.setBook(book);
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setPrice(itemPrice);
            orderItem.setTotalPrice(itemTotal);

            order.addItem(orderItem);

            orderTotal = orderTotal.add(itemTotal);

            // Reduce stock
            book.setStockQuantity(
                    book.getStockQuantity()
                            - itemRequest.getQuantity()
            );

            bookRepository.save(book);
        }

        order.setTotalAmount(orderTotal);

        Order savedOrder = orderRepository.save(order);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedOrder);
    }

    // =========================
    // ADMIN - GET ALL ORDERS
    // =========================

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Order>> getAllOrders() {

        return ResponseEntity.ok(
                orderRepository.findAll()
        );
    }

    // =========================
    // CUSTOMER / ADMIN
    // GET ORDER BY ID
    // =========================

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
    public ResponseEntity<Order> getOrderById(
            @PathVariable Long id) {

        return orderRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // =========================
    // CUSTOMER - OWN ORDERS
    // =========================

    @GetMapping("/customer/{email}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<List<Order>> getCustomerOrders(
            @PathVariable String email) {

        return ResponseEntity.ok(
                orderRepository.findByCustomerEmail(email)
        );
    }

    // =========================
    // ADMIN - UPDATE STATUS
    // =========================

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Order> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        return orderRepository.findById(id)
                .map(order -> {

                    order.setStatus(status.toUpperCase());

                    return ResponseEntity.ok(
                            orderRepository.save(order)
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // =========================
    // ADMIN - DELETE ORDER
    // =========================

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteOrder(
            @PathVariable Long id) {

        if (!orderRepository.existsById(id)) {

            return ResponseEntity.notFound().build();
        }

        orderRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}