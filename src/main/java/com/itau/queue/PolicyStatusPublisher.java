package com.itau.queue;

import com.itau.config.RabbitMqConfig;
import com.itau.dto.PolicyStatusChangedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class PolicyStatusPublisher {

    private final RabbitTemplate rabbitTemplate;

    public PolicyStatusPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishStatusChangedEvent(PolicyStatusChangedEvent event) {
        log.info("Enviando mudança de status para a fila");
        String routingKey = "policy.status." + event.getNewStatus().toLowerCase();
        rabbitTemplate.convertAndSend(RabbitMqConfig.EXCHANGE, routingKey, event);
    }
}
