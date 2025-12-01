package com.example.orders_service.dto.order;

import java.math.BigDecimal;

public class OrderRequestDTO {

    public String username;
    public String symbol;
    public String side;
    public String type;
    public BigDecimal price;
    public int quantity;
    public String duration;
}
