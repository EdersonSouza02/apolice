package com.itau.queue;

import com.itau.config.RabbitMqConfig;
import com.itau.dto.SubscriptionEvent;
import com.itau.service.SubscriptionService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class SubscriptionListener {
    private final SubscriptionService processor;
    public SubscriptionListener(SubscriptionService processor) { this.processor = processor; }

    @RabbitListener(queues = RabbitMqConfig.SUBSCRIPTION_QUEUE)
    public void onSubscription(SubscriptionEvent event) {
        processor.process(event);
    }
}

