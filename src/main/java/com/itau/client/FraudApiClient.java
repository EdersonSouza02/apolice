package com.itau.client;


import com.itau.dto.FraudCheckResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.UUID;

@Component
public class FraudApiClient {

    private final RestTemplate restTemplate;

    public FraudApiClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public FraudCheckResponse checkFraud(UUID orderId) {
        String fraudApiBaseUrl = "http://localhost:8080";
        String url = fraudApiBaseUrl + "/fraud-check/" + orderId.toString();
        return restTemplate.getForObject(url, FraudCheckResponse.class);
    }
}