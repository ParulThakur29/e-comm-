package com.shopease.backend;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;

    public OrderController(
            OrderRepository orderRepository,
            CartRepository cartRepository) {

        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
    }

    // GET ALL ORDERS
    @GetMapping
    public List<Order> getOrders() {
        return orderRepository.findAll();
    }

    // GET ONE ORDER
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrder(
            @PathVariable Long id) {

        return orderRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // CREATE ORDER
    @PostMapping
    public ResponseEntity<Order> createOrder(
            @RequestBody Order order) {

        order.setStatus("PLACED");
        order.setCreatedAt(LocalDateTime.now());

        Order savedOrder =
                orderRepository.save(order);

        cartRepository.deleteAll();

        return ResponseEntity.ok(savedOrder);
    }

    // UPDATE ORDER STATUS
    @PutMapping("/{id}/status")
    public ResponseEntity<Order> updateStatus(
            @PathVariable Long id,
            @RequestParam String status) {

        return orderRepository.findById(id)
                .map(order -> {

                    order.setStatus(
                            status.toUpperCase()
                    );

                    Order updated =
                            orderRepository.save(order);

                    return ResponseEntity.ok(updated);
                })
                .orElse(
                        ResponseEntity.notFound().build()
                );
    }
}