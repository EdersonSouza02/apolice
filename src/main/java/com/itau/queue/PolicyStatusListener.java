package com.itau.queue;

import com.itau.config.RabbitMqConfig;
import com.itau.dto.PolicyStatusChangedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PolicyStatusListener {

    private static final Logger log = LoggerFactory.getLogger(PolicyStatusListener.class);

    @RabbitListener(queues = RabbitMqConfig.POLICY_STATUS_QUEUE)
    public void onPolicyStatusChanged(PolicyStatusChangedEvent event) {
        log.info("Mudança de status para Policy com Id: policyId={}, newStatus={}, at={}",
                event.getPolicyId(), event.getNewStatus(), event.getChangedAt());

    }
}
