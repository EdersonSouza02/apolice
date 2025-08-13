package com.itau.dto;

import com.itau.domain.enums.SubscriptionEventDecision;
import jakarta.annotation.Nonnull;

import java.util.UUID;

public record SubscriptionEvent(@Nonnull UUID policyId, String authorizationStatus) {

    public SubscriptionEventDecision status() {
        return SubscriptionEventDecision.from(authorizationStatus);
    }
}