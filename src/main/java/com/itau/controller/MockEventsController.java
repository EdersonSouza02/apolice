package com.itau.controller;

import com.itau.config.RabbitMqConfig;
import com.itau.dto.PaymentEvent;
import com.itau.dto.SubscriptionEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/mocks")
public class MockEventsController {

    private final RabbitTemplate rabbitTemplate;

    public MockEventsController(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @PostMapping("/payments")
    public ResponseEntity<Void> mockPayment(@RequestBody PaymentEvent event) {
        rabbitTemplate.convertAndSend(RabbitMqConfig.EXCHANGE, "payment.mock", event);
        return ResponseEntity.accepted().build();
    }

    @PostMapping("/subscription")
    public ResponseEntity<Void> mockSubscription(@RequestBody SubscriptionEvent event) {
        rabbitTemplate.convertAndSend(RabbitMqConfig.EXCHANGE, "subscriptions.mock", event);
        return ResponseEntity.accepted().build();
    }

}