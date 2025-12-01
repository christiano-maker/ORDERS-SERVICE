package com.example.orders_service.dto.order;

import java.math.BigDecimal;

public class OrderUpdateDTO {
    public Long orderId;
    public BigDecimal newPrice;
    public Integer newQuantity;
}