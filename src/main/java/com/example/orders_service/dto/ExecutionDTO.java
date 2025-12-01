package com.example.orders_service.dto;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExecutionDTO {
    @NotBlank
    private String symbol;

    @NotNull
    private BigDecimal price;

    @Min(1)
    private Integer quantity;

    @NotBlank
    private String buyer;

    @NotBlank
    private String seller;

    private Instant timestamp;
}
