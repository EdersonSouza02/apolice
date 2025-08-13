package com.itau.controller;

import com.itau.dto.FraudCheckResponse;
import com.itau.dto.FraudOccurrence;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/fraud-check")
public class FraudController {

    @GetMapping("/{orderId}")
    public FraudCheckResponse getFraudCheck(@PathVariable UUID orderId) {

        FraudCheckResponse response = new FraudCheckResponse();
        response.setOrderId(orderId);
        response.setCustomerId(UUID.randomUUID());
        response.setAnalyzedAt(Instant.now());
        response.setClassification("HIGH_RISK");

        FraudOccurrence occ1 = new FraudOccurrence();
        occ1.setId(UUID.randomUUID());
        occ1.setProductId(78900069);
        occ1.setType("FRAUD");
        occ1.setDescription("Attempted Fraudulent transaction");
        occ1.setCreatedAt(Instant.now().minusSeconds(3600));
        occ1.setUpdatedAt(Instant.now().minusSeconds(3600));

        FraudOccurrence occ2 = new FraudOccurrence();
        occ2.setId(UUID.randomUUID());
        occ2.setProductId(104445569);
        occ2.setType("SUSPICION");
        occ2.setDescription("Unusual activity flagged for review");
        occ2.setCreatedAt(Instant.now().minusSeconds(7200));
        occ2.setUpdatedAt(Instant.now().minusSeconds(7200));

        response.setOccurrences(List.of(occ1, occ2));

        return response;
    }
}
