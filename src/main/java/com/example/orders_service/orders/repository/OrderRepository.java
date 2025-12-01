package com.example.orders_service.orders.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.orders_service.orders.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long>{

    Optional<Order> findById(Long id);

     // Meilleur ordre de vente pour un acheteur (plus bas prix)
    @Query("SELECT o FROM Order o WHERE o.symbol = :symbol AND o.side = 'SELL' AND o.price <= :price AND o.status = 'WORKING' ORDER BY o.price ASC, o.timestamp ASC")
    List<Order> findMatchingSellers(@Param("symbol") String symbol, @Param("price") BigDecimal price);

    // Meilleur ordre d'achat pour un vendeur (plus haut prix)
    @Query("SELECT o FROM Order o WHERE o.symbol = :symbol AND o.side = 'BUY' AND o.price >= :price AND o.status = 'WORKING' ORDER BY o.price DESC, o.timestamp ASC")
    List<Order> findMatchingBuyers(@Param("symbol") String symbol, @Param("price") BigDecimal price);
}
