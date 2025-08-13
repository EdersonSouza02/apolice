package com.itau.domain.entity;

import com.itau.domain.enums.RequestStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "policy_status_history")
public class StatusHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status;

    @Column(nullable = false)
    private Instant timestamp;

    protected StatusHistory() {}

    public StatusHistory(RequestStatus status, Instant timestamp) {
        this.status = status;
        this.timestamp = timestamp;
    }

    public UUID getId() { return id; }
    public RequestStatus getStatus() { return status; }
    public Instant getTimestamp() { return timestamp; }
}
