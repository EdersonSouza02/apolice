package com.itau.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@ToString
public class FraudOccurrence {
    private UUID id;
    private long productId;
    private String type;
    private String description;
    private Instant createdAt;
    private Instant updatedAt;
}