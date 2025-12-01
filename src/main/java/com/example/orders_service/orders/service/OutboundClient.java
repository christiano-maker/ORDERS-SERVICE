package com.example.orders_service.orders.service;

import com.example.orders_service.dto.ExecutionDTO;
import java.math.BigDecimal;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class OutboundClient {

    @Value("${GATEWAY_BASE_URL:http://krakend:8080}")
    private String gatewayBaseUrl;

    private final WebClient client = WebClient.builder().build();

    public BigDecimal getBalance(String username) {
        Map<?, ?> res = client.get()
            .uri(gatewayBaseUrl + "/api/balance/" + username)
            .retrieve()
            .bodyToMono(Map.class)
            .block();
        return new BigDecimal(res.get("balance").toString());
    }

    public void recordExecution(ExecutionDTO dto) {
        client.post()
            .uri(gatewayBaseUrl + "/api/executions")
            .bodyValue(dto)
            .retrieve()
            .toBodilessEntity()
            .block();
    }
}
