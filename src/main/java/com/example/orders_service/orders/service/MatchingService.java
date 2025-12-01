package com.example.orders_service.orders.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.orders_service.dto.ExecutionDTO;
import com.example.orders_service.orders.entity.Order;
import com.example.orders_service.orders.repository.OrderRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MatchingService {

    private final OrderRepository orderRepository;
    private final OutboundClient outboundClient;  // 🔹 appel au microservice executions-service

    @Transactional
    public void match(Order newOrder) {
        if (!"LIMIT".equalsIgnoreCase(newOrder.getType()) && !"MARKET".equalsIgnoreCase(newOrder.getType())) {
            return; // ne pas traiter d'autres types d’ordres
        }

        // 🔹 Récupérer les contreparties selon le côté (BUY / SELL)
        List<Order> counterparts = newOrder.getSide().equalsIgnoreCase("BUY")
                ? orderRepository.findMatchingSellers(newOrder.getSymbol(), newOrder.getPrice())
                : orderRepository.findMatchingBuyers(newOrder.getSymbol(), newOrder.getPrice());

        for (Order counter : counterparts) {
            if (newOrder.getQuantity() == 0) break;

            int tradedQty = Math.min(newOrder.getQuantity(), counter.getQuantity());
            BigDecimal tradePrice = counter.getPrice() != null ? counter.getPrice() : newOrder.getPrice();

            // 🔹 Mettre à jour les quantités
            newOrder.setQuantity(newOrder.getQuantity() - tradedQty);
            counter.setQuantity(counter.getQuantity() - tradedQty);

            // 🔹 Mettre à jour les statuts
            counter.setStatus(counter.getQuantity() == 0 ? "FILLED" : "PARTIALLY_FILLED");
            newOrder.setStatus(newOrder.getQuantity() == 0 ? "FILLED" : "PARTIALLY_FILLED");

            // 🔹 Créer un DTO d’exécution
            ExecutionDTO exec = ExecutionDTO.builder()
                    .symbol(newOrder.getSymbol())
                    .price(tradePrice)
                    .quantity(tradedQty)
                    .buyer(newOrder.getSide().equalsIgnoreCase("BUY") ? newOrder.getUsername() : counter.getUsername())
                    .seller(newOrder.getSide().equalsIgnoreCase("SELL") ? newOrder.getUsername() : counter.getUsername())
                    .timestamp(Instant.now())
                    .build();

            // 🔹 Envoyer l’exécution au microservice executions-service via KrakenD
            outboundClient.recordExecution(exec);

            // 🔹 Persister la contrepartie mise à jour
            orderRepository.save(counter);
        }

        // 🔹 Persister la mise à jour de l’ordre initial
        orderRepository.save(newOrder);
    }
}
