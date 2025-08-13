package com.itau.domain.enums;

public enum PaymentDecision {
    CONFIRMED, REJECTED;
    public static PaymentDecision from(String s) {
        return PaymentDecision.valueOf(s.toUpperCase());
    }
}
