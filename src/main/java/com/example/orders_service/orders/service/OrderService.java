package com.example.orders_service.orders.service;

import java.math.BigDecimal;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.orders_service.dto.order.OrderRequestDTO;
import com.example.orders_service.dto.order.OrderUpdateDTO;
import com.example.orders_service.orders.entity.Order;
import com.example.orders_service.orders.repository.OrderRepository;
import com.example.orders_service.orders.service.OutboundClient;

import jakarta.transaction.Transactional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final MatchingService matchingService;
    private final OutboundClient outboundClient;
   

    public OrderService(OrderRepository orderRepository,
                        OutboundClient outboundClient,
                        MatchingService matchingService) {
        this.orderRepository = orderRepository;
        this.outboundClient = outboundClient;
        this.matchingService = matchingService;
    }

    @Transactional
    public Order placeOrder(OrderRequestDTO dto) {
        // 1️⃣ Sanity checks
        if (dto.quantity <= 0) throw new IllegalArgumentException("Quantity must be > 0");
        if (dto.symbol == null || dto.symbol.isBlank()) throw new IllegalArgumentException("Symbol required");
        if ("LIMIT".equalsIgnoreCase(dto.type) && (dto.price == null || dto.price.compareTo(BigDecimal.ZERO) <= 0))
            throw new IllegalArgumentException("Limit price must be positive");

        // 2️⃣ Validation pré-trade simple (ex : solde suffisant)
        BigDecimal balance = outboundClient.getBalance(dto.username);
      // BigDecimal balance = BigDecimal.valueOf(1000000); // Pour tests locaux sans auth-service
        BigDecimal cost = dto.price != null ? dto.price.multiply(BigDecimal.valueOf(dto.quantity)) : BigDecimal.ZERO;

        if ("BUY".equalsIgnoreCase(dto.side) && balance.compareTo(cost) < 0)
            throw new RuntimeException("Insufficient funds");

        // 3️⃣ Création et persistance
        Order order = new Order();
        order.setUsername(dto.username);
        order.setSymbol(dto.symbol);
        order.setSide(dto.side);
        order.setType(dto.type);
        order.setPrice(dto.price);
        order.setQuantity(dto.quantity);
        order.setStatus("WORKING");
        order.setTimestamp(Instant.now());
        orderRepository.save(order);

        // 🔹 Appel du moteur d’appariement
        matchingService.match(order);

        return order;
    }

    @Transactional
    public Order modifyOrder(String username, OrderUpdateDTO dto) {
        Order order = orderRepository.findById(dto.orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        // Vérifier que l’utilisateur est bien le propriétaire
        if (!order.getUsername().equals(username))
            throw new RuntimeException("Unauthorized: not your order");

        // Vérifier l’état
        if ("FILLED".equalsIgnoreCase(order.getStatus()) || "CANCELED".equalsIgnoreCase(order.getStatus()))
            throw new RuntimeException("Order cannot be modified");

        // Appliquer les changements
        if (dto.newPrice != null) order.setPrice(dto.newPrice);
        if (dto.newQuantity != null && dto.newQuantity > 0) order.setQuantity(dto.newQuantity);
        order.setTimestamp(Instant.now());
        order.setStatus("REPLACED");

        orderRepository.save(order);
        return order;
    }

    @Transactional
    public Order cancelOrder(String username, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!order.getUsername().equals(username))
            throw new RuntimeException("Unauthorized: not your order");

        if ("FILLED".equalsIgnoreCase(order.getStatus()) || "CANCELED".equalsIgnoreCase(order.getStatus()))
            throw new RuntimeException("Order already finalized");

        order.setStatus("CANCELED");
        order.setTimestamp(Instant.now());
        orderRepository.save(order);
        return order;
    }
}