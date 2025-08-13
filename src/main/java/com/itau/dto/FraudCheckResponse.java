package com.itau.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@ToString
public class FraudCheckResponse{
    private UUID orderId;
    private UUID customerId;
    private Instant analyzedAt;
    private String classification;
    private List<FraudOccurrence> occurrences;

}
