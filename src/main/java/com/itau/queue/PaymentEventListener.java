package com.itau.queue;

import com.itau.config.RabbitMqConfig;
import com.itau.dto.PaymentEvent;
import com.itau.service.PaymentService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PaymentEventListener {

    private final PaymentService paymentService;

    public PaymentEventListener(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @RabbitListener(queues = RabbitMqConfig.PAYMENT_QUEUE)
    public void onPaymentEvent(PaymentEvent event) {
        paymentService.process(event);

    }
}