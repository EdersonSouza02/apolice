package com.itau.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
public class PolicyStatusChangedEvent {

    private UUID policyId;
    private String newStatus;
    private Instant changedAt;

    public PolicyStatusChangedEvent(){

    }

    public PolicyStatusChangedEvent(UUID policyId, String newStatus, Instant changedAt) {
        this.policyId = policyId;
        this.newStatus = newStatus;
        this.changedAt = changedAt;
    }
}