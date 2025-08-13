package com.itau.domain.enums;

public enum SubscriptionEventDecision {
    AUTHORIZED, DENIED;
    public static SubscriptionEventDecision from(String s) {
        return SubscriptionEventDecision.valueOf(s.toUpperCase());
    }
}

