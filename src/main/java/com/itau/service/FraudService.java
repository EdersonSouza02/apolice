package com.itau.service;

import com.itau.client.FraudApiClient;
import com.itau.domain.entity.Policy;
import com.itau.domain.enums.ClientClassification;
import com.itau.domain.enums.RequestStatus;
import com.itau.dto.PolicyStatusChangedEvent;
import com.itau.queue.PolicyStatusPublisher;
import com.itau.repository.PolicyRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
public class FraudService {

    private final RiskValidationService riskValidationService;

    private final FraudApiClient fraudApiClient;

    private final PolicyStatusPublisher policyStatusPublisher;

    private final PolicyRepository repository;


    public FraudService(RiskValidationService riskValidationService, FraudApiClient fraudApiClient, PolicyStatusPublisher policyStatusPublisher, PolicyRepository repository) {
        this.riskValidationService = riskValidationService;
        this.fraudApiClient = fraudApiClient;
        this.policyStatusPublisher = policyStatusPublisher;
        this.repository = repository;
    }


    public Policy handleFraud(UUID id, Policy request) {

        log.info("Buscando informações na API de Fraude..");
        var fraudResponse = fraudApiClient.checkFraud(id);

        if (fraudResponse != null) {
            var classification = mapClassification(fraudResponse.getClassification());

            request.setClientClassification(classification);

            log.info("Validando risco do Cliente..");
            boolean valid = riskValidationService.validate(request);

            publishEvent(request, valid);
            return repository.save(request);
        }

        return request;
    }

    private void publishEvent(Policy request, boolean valid) {
        if (valid) {
            if (request.changeStatus(RequestStatus.VALIDATED)) {
                policyStatusPublisher.publishStatusChangedEvent(
                        new PolicyStatusChangedEvent(request.getId(), RequestStatus.VALIDATED.name(), Instant.now())
                );
            }
            if (request.changeStatus(RequestStatus.PENDING)) {
                policyStatusPublisher.publishStatusChangedEvent(
                        new PolicyStatusChangedEvent(request.getId(), RequestStatus.PENDING.name(), Instant.now())
                );
            }
        } else {
            if (request.changeStatus(RequestStatus.REJECT)) {
                policyStatusPublisher.publishStatusChangedEvent(
                        new PolicyStatusChangedEvent(request.getId(), RequestStatus.REJECT.name(), Instant.now())
                );
            }

        }
    }

    private ClientClassification mapClassification(String classification) {
        return switch (classification.toUpperCase()) {
            case "REGULAR" -> ClientClassification.REGULAR;
            case "HIGH_RISK", "ALTO_RISCO" -> ClientClassification.ALTO_RISCO;
            case "PREFERENTIAL", "PREFERENCIAL" -> ClientClassification.PREFERENCIAL;
            case "NO_INFORMATION", "SEM_INFORMACAO" -> ClientClassification.SEM_INFORMACAO;
            default -> ClientClassification.SEM_INFORMACAO;
        };
    }
}
