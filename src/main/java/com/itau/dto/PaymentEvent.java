package com.itau.dto;


import com.itau.domain.enums.PaymentDecision;
import jakarta.annotation.Nonnull;

import java.util.UUID;

public record PaymentEvent(@Nonnull UUID policyId, String paymentStatus) {
    public PaymentDecision status() {
        return PaymentDecision.from(paymentStatus);

    }
}
