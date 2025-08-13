package com.itau.service;

import com.itau.domain.entity.Policy;
import com.itau.domain.enums.RequestStatus;
import com.itau.dto.PaymentEvent;
import com.itau.dto.PolicyStatusChangedEvent;
import com.itau.exception.PolicyNotFoundException;
import com.itau.queue.PolicyStatusPublisher;
import com.itau.repository.PolicyRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PaymentService {

    private final PolicyRepository repository;
    private final PolicyStatusPublisher statusPublisher;

    public PaymentService(PolicyRepository repository, PolicyStatusPublisher statusPublisher) {
        this.repository = repository;
        this.statusPublisher = statusPublisher;
    }

    @Transactional
    public void process(PaymentEvent event) {

        var policy = repository.findById(event.policyId())
                .orElseThrow(() -> new PolicyNotFoundException(event.policyId()));

        log.info("Pagamento recebido: policyId={} decision={}", event.policyId(), event.paymentStatus());

        if (isFinal(policy)) {
            log.info("Policy {} já finalizada com status {}.", policy.getId(), policy.getStatus());
            return;
        }

        switch (event.status()) {
            case CONFIRMED -> handleConfirmed(policy);
            case REJECTED  -> handleRejected(policy);
        }


        repository.save(policy);

        attemptApproveIfReady(policy);
    }

    private void handleConfirmed(Policy policy) {
        policy.setPaymentConfirmed(true);

        if (policy.getStatus() == RequestStatus.VALIDATED) {
            changeStatusAndPublish(policy, RequestStatus.PENDING);
        }
    }

    private void handleRejected(Policy policy) {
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

    private void changeStatusAndPublish(Policy policy, RequestStatus status) {
        if (policy.changeStatus(status)) {
            statusPublisher.publishStatusChangedEvent(
                    new PolicyStatusChangedEvent(policy.getId(), status.name(), java.time.Instant.now())
            );
        }
    }
}
