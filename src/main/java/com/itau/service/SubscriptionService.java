package com.itau.service;

import com.itau.domain.entity.Policy;
import com.itau.domain.enums.RequestStatus;
import com.itau.dto.PolicyStatusChangedEvent;
import com.itau.dto.SubscriptionEvent;
import com.itau.exception.PolicyNotFoundException;
import com.itau.queue.PolicyStatusPublisher;
import com.itau.repository.PolicyRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@Slf4j
public class SubscriptionService {

    private final PolicyRepository repository;
    private final PolicyStatusPublisher publisher;

    public SubscriptionService(PolicyRepository repository, PolicyStatusPublisher publisher) {
        this.repository = repository;
        this.publisher = publisher;
    }

    @Transactional
    public void process(SubscriptionEvent event) {
        Policy policy = repository.findById(event.policyId())
                .orElseThrow(() -> new PolicyNotFoundException(event.policyId()));

        log.info("Autorização de subscrição do seguro recebida para Apólice: policyId={} decision={}", event.policyId(), event.authorizationStatus());

        if (isFinal(policy)) {
            log.info("Policy {} já finalizada com status: {}.", policy.getId(), policy.getStatus());
            return;
        }

        switch (event.status()) {
            case AUTHORIZED -> handleAuthorized(policy);
            case DENIED     -> handleDenied(policy);
        }

        repository.save(policy);

        attemptApproveIfReady(policy);
    }

    private void handleAuthorized(Policy policy) {
        policy.setSubscriptionAuthorized(true);

        if (policy.getStatus() == RequestStatus.VALIDATED) {
            changeStatusAndPublish(policy, RequestStatus.PENDING);
        }
    }

    private void handleDenied(Policy policy) {
        changeStatusAndPublish(policy, RequestStatus.REJECT);
    }

    private void attemptApproveIfReady(Policy policy) {
        if (policy.isPaymentConfirmed() && policy.isSubscriptionAuthorized()) {
            changeStatusAndPublish(policy, RequestStatus.APPROVED);
        }
    }

    private boolean isFinal(Policy policy) {
        return policy.getStatus() == RequestStatus.APPROVED
                || policy.getStatus() == RequestStatus.REJECT
                || policy.getStatus() == RequestStatus.CANCELED;
    }

    private void changeStatusAndPublish(Policy policy, RequestStatus target) {
        if (policy.changeStatus(target)) {
            publisher.publishStatusChangedEvent(
                    new PolicyStatusChangedEvent(policy.getId(), target.name(), Instant.now())
            );
        }
    }
}
