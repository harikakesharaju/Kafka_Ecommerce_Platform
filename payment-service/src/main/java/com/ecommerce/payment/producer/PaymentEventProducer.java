package com.ecommerce.payment.producer;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ecommerce.payment.dto.PaymentProcessedEvent;

@Component
public class PaymentEventProducer {

    private static final String TOPIC = "payment-processed";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public PaymentEventProducer(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper) {

        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishPaymentProcessed(PaymentProcessedEvent event)
            throws Exception {

        String message = objectMapper.writeValueAsString(event);

        kafkaTemplate.send(
                TOPIC,
                event.getOrderId().toString(),
                message
        ).get();

        System.out.println(
                "Published PaymentProcessed event: " + message
        );
    }
}