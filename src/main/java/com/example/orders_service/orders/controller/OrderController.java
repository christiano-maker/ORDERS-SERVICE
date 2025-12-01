package com.example.orders_service.orders.controller;

import com.example.orders_service.dto.order.OrderRequestDTO;
import com.example.orders_service.dto.order.OrderUpdateDTO;
import com.example.orders_service.orders.entity.Order;
import com.example.orders_service.orders.service.OrderService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<?> placeOrder(@RequestBody OrderRequestDTO dto) {
        Order order = orderService.placeOrder(dto);
        return ResponseEntity.ok(order);
    }

    @PutMapping("/modify")
    public ResponseEntity<?> modify(@RequestParam String username, @RequestBody OrderUpdateDTO dto) {
        Order updated = orderService.modifyOrder(username, dto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/cancel/{id}")
    public ResponseEntity<?> cancel(@RequestParam String username, @PathVariable Long id) {
        Order canceled = orderService.cancelOrder(username, id);
        return ResponseEntity.ok(canceled);
    }
}
