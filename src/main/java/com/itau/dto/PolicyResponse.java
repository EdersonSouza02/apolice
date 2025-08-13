package com.itau.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.itau.domain.enums.RequestStatus;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
public class PolicyResponse{

    private UUID id;

    @JsonProperty("customer_id")
    private UUID customerId;

    @JsonProperty("product_id")
    private UUID productId;

    private String category;

    @JsonProperty("salesChannel")
    private String salesChannel;

    @JsonProperty("paymentMethod")
    private String paymentMethod;

    private RequestStatus status;

    private Instant createdAt;

    private Instant finishedAt;

    @JsonProperty("total_monthly_premium_amount")
    private BigDecimal totalMonthlyPremiumAmount;

    @JsonProperty("insured_amount")
    private BigDecimal insuredAmount;

    private Map<String, BigDecimal> coverages;

    private List<String> assistances;

    private List<StatusHistoryDTO> history;


    public static class StatusHistoryDTO {
        private RequestStatus status;
        private Instant timestamp;

        public StatusHistoryDTO(RequestStatus status, Instant timestamp) {
            this.status = status;
            this.timestamp = timestamp;
        }

        public RequestStatus getStatus() { return status; }
        public Instant getTimestamp() { return timestamp; }
    }
}
