package com.itau.factory;

import com.itau.domain.entity.Policy;
import com.itau.domain.enums.Category;
import com.itau.domain.enums.PaymentMethod;
import com.itau.domain.enums.RequestStatus;
import com.itau.domain.enums.SalesChannel;
import com.itau.dto.CreatePolicyRequest;
import com.itau.dto.PolicyResponse;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class PolicyFactory {

    public Policy from(CreatePolicyRequest dto, UUID id) {
        var category = Category.valueOf(dto.getCategory().toUpperCase());
        var sales = SalesChannel.valueOf(dto.getSalesChannel().toUpperCase());
        var payment = PaymentMethod.valueOf(dto.getPaymentMethod().toUpperCase());

        Policy p = new Policy(
                id, dto.getCustomerId(), dto.getProductId(),
                category, sales, payment,
                dto.getTotalMonthlyPremiumAmount(), dto.getInsuredAmount()
        );
        p.setCoverages(dto.getCoverages());
        p.setAssistances(dto.getAssistances());
        p.changeStatus(RequestStatus.RECEIVED);
        p.setCreatedAt(Instant.now());
        return p;
    }

    public PolicyResponse toResponse(Policy entity) {

        PolicyResponse response = new PolicyResponse();
        response.setId(entity.getId());
        response.setCustomerId(entity.getCustomerId());
        response.setProductId(entity.getProductId());
        response.setCategory(entity.getCategory().name());
        response.setSalesChannel(entity.getSalesChannel().name());
        response.setPaymentMethod(entity.getPaymentMethod().name());
        response.setStatus(entity.getStatus());
        response.setCreatedAt(entity.getCreatedAt());
        response.setFinishedAt(entity.getFinishedAt());
        response.setTotalMonthlyPremiumAmount(entity.getTotalMonthlyPremiumAmount());
        response.setInsuredAmount(entity.getInsuredAmount());
        response.setCoverages(entity.getCoverages());
        response.setAssistances(entity.getAssistances());

        var history = entity.getHistory().stream()
                .map(h -> new PolicyResponse.StatusHistoryDTO(h.getStatus(), h.getTimestamp()))
                .toList();

        response.setHistory(history);

        return response;
    }
}
