
package com.ecommerce.payment.consumer;

import java.time.LocalDateTime;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.ecommerce.payment.dto.InventoryReservedEvent;
import com.ecommerce.payment.dto.PaymentProcessedEvent;
import com.ecommerce.payment.dto.PaymentRequest;
import com.ecommerce.payment.entity.Payment;
import com.ecommerce.payment.producer.PaymentEventProducer;
import com.ecommerce.payment.service.PaymentService;

@Component
public class InventoryReservedConsumer {

    private final PaymentService paymentService;
    private final PaymentEventProducer eventProducer;
    private final ObjectMapper objectMapper;

    public InventoryReservedConsumer(
            PaymentService paymentService,
            PaymentEventProducer eventProducer,
            ObjectMapper objectMapper) {

        this.paymentService = paymentService;
        this.eventProducer = eventProducer;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = "inventory-reserved",
            groupId = "payment-service-group"
    )
    public void consume(String message) throws Exception {

        System.out.println(
                "Received InventoryReserved event: " + message
        );

        InventoryReservedEvent event =
                objectMapper.readValue(
                        message,
                        InventoryReservedEvent.class
                );

        if (!"RESERVED".equals(event.getStatus())) {
            System.out.println(
                    "Inventory is not reserved. Skipping payment."
            );
            return;
        }

        // 1. Build payment request using inventory event data
        PaymentRequest request = new PaymentRequest();

        request.setOrderId(event.getOrderId());
        request.setCustomerId(event.getCustomerId());
        request.setAmount(event.getAmount());

        // Demo configuration for simulated gateway
        request.setCurrency("INR");
        request.setPaymentMethod("UPI");
        request.setPaymentToken("tok_success");

        request.setIdempotencyKey(
                "order-" + event.getOrderId()
                + "-payment-attempt-1"
        );

        // 2. Create payment intent
        Payment payment =
                paymentService.createPaymentIntent(request);

        System.out.println(
                "Payment intent created/found. Payment ID: "
                + payment.getId()
        );

        // 3. Execute payment through simulated gateway
        Payment processedPayment =
                paymentService.executePayment(
                        payment.getId(),
                        request.getPaymentToken()
                );

        System.out.println(
                "Payment completed with status: "
                + processedPayment.getStatus()
        );

        // 4. Build payment result event
        PaymentProcessedEvent result =
                new PaymentProcessedEvent();

        result.setPaymentId(processedPayment.getId());
        result.setOrderId(processedPayment.getOrderId());
        result.setCustomerId(processedPayment.getCustomerId());
        result.setAmount(processedPayment.getAmount());
        result.setStatus(processedPayment.getStatus().name());

        result.setTransactionId(
                processedPayment.getGatewayTransactionId()
        );

        result.setFailureReason(
                processedPayment.getFailureReason()
        );

        result.setProcessedAt(LocalDateTime.now());

        // 5. Publish payment result
        eventProducer.publishPaymentProcessed(result);
    }
}
