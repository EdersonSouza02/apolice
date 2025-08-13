package com.itau.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Getter
@Setter
public class CreatePolicyRequest {

    @NotNull
    @JsonProperty("customer_id")
    private UUID customerId;

    @NotNull
    @JsonProperty("product_id")
    private UUID productId;

    @NotNull
    private String category;

    @NotNull
    @JsonProperty("salesChannel")
    private String salesChannel;

    @NotNull
    @JsonProperty("paymentMethod")
    private String paymentMethod;

    @NotNull
    @DecimalMin("0.0")
    @JsonProperty("total_monthly_premium_amount")
    private BigDecimal totalMonthlyPremiumAmount;

    @NotNull
    @DecimalMin("0.0")
    @JsonProperty("insured_amount")
    private BigDecimal insuredAmount;

    @NotNull
    private Map<String, BigDecimal> coverages;

    @NotNull
    private List<String> assistances;
}
