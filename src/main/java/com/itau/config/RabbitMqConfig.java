package com.itau.config;

import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.core.*;


@Configuration
public class RabbitMqConfig {

    public static final String EXCHANGE = "policy.exchange";
    public static final String POLICY_STATUS_QUEUE = "policy.status.queue";
    public static final String PAYMENT_QUEUE = "payment.events";
    public static final String SUBSCRIPTION_QUEUE = "subscriptions.events";

    @Bean
    public TopicExchange policyExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue policyStatusQueue() {
        return new Queue(POLICY_STATUS_QUEUE, true);
    }

    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    @Bean
    public Jackson2JsonMessageConverter jackson2MessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jackson2MessageConverter());
        return template;
    }
    @Bean
    public Queue paymentQueue() {
        return new Queue(PAYMENT_QUEUE, true);
    }

    @Bean
    public Queue underwritingQueue() {
        return new Queue(SUBSCRIPTION_QUEUE, true);
    }
    @Bean
    public Binding bindPayment(Queue paymentQueue, TopicExchange policyExchange) {
        return BindingBuilder.bind(paymentQueue).to(policyExchange).with("payment.#");
    }

    @Bean
    public Binding bindSubscription(Queue underwritingQueue, TopicExchange policyExchange) {
        return BindingBuilder.bind(underwritingQueue).to(policyExchange).with("subscriptions.#");
    }
    @Bean
    public Binding bindPolicyStatus(Queue policyStatusQueue, TopicExchange policyExchange) {
        return BindingBuilder.bind(policyStatusQueue)
                .to(policyExchange)
                .with("policy.status.*");
    }
}
