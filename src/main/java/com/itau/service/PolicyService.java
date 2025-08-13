package com.itau.service;

import com.itau.dto.CreatePolicyRequest;
import com.itau.dto.PolicyResponse;
import com.itau.dto.PolicyStatusChangedEvent;
import com.itau.domain.entity.Policy;
import com.itau.domain.enums.*;
import com.itau.exception.PolicyCancelNotAllowedException;
import com.itau.exception.PolicyNotFoundException;
import com.itau.factory.PolicyFactory;
import com.itau.queue.PolicyStatusPublisher;
import com.itau.repository.PolicyRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
public class PolicyService {

    private final PolicyRepository repository;

    private final PolicyStatusPublisher policyStatusPublisher;

    private final PolicyFactory policyFactory;

    private final FraudService fraudService;

    public PolicyService(PolicyRepository repository, PolicyStatusPublisher policyStatusPublisher, PolicyFactory policyFactory, FraudService fraudService) {
        this.repository = repository;
        this.policyStatusPublisher = policyStatusPublisher;
        this.policyFactory = policyFactory;
        this.fraudService = fraudService;
    }

    public PolicyResponse createPolicy(CreatePolicyRequest dto) {
        UUID id = UUID.randomUUID();

        var policy = policyFactory.from(dto, id);

        var created = repository.save(policy);

        var policyWithInfoFraud = fraudService.handleFraud(id, created);

        log.info("Apólice criada com os dados: {}" , policyWithInfoFraud);

        return policyFactory.toResponse(policyWithInfoFraud);
    }


    public Optional<Policy> findById(UUID id) {
        return Optional.ofNullable(repository.findById(id)
                .orElseThrow(() -> new PolicyNotFoundException(id)));
    }



    public List<PolicyResponse> findByCustomerId(UUID customerId) {
        return repository.findByCustomerId(customerId)
                .stream()
                .map(policyFactory::toResponse)
                .toList();

    }

    @Transactional
    public void cancelPolicy(UUID id) {

        var policy = repository.findById(id)
                .orElseThrow(() -> new PolicyNotFoundException(id));

        if (policy.getStatus() == RequestStatus.APPROVED ||
                policy.getStatus() == RequestStatus.REJECT||
                policy.getStatus() == RequestStatus.CANCELED) {
            throw new PolicyCancelNotAllowedException(id, policy.getStatus());
        }

        var changed = policy.changeStatus(RequestStatus.CANCELED);
        if (!changed) {
            throw new PolicyCancelNotAllowedException(id, policy.getStatus());
        }

        repository.save(policy);

        policyStatusPublisher.publishStatusChangedEvent(
                new PolicyStatusChangedEvent(policy.getId(),
                        RequestStatus.CANCELED.name(),
                        Instant.now())
        );
    }
}
