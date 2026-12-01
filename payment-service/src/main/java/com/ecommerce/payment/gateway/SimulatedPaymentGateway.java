package com.ecommerce.payment.gateway;

import java.util.UUID;

import org.springframework.stereotype.Component;

import com.ecommerce.payment.gateway.dto.GatewayPaymentRequest;
import com.ecommerce.payment.gateway.dto.GatewayPaymentResponse;

@Component
public class SimulatedPaymentGateway implements PaymentGateway {

	@Override
	public GatewayPaymentResponse processPayment(GatewayPaymentRequest request) {

		System.out.println("========== SIMULATED PAYMENT GATEWAY ==========");
		System.out.println("Processing order: " + request.getOrderId());
		System.out.println("Amount: " + request.getAmount());
		System.out.println("Currency: " + request.getCurrency());

		String token = request.getPaymentToken();

		// Simulate successful payment
		if ("tok_success".equals(token)) {

			String transactionId = "TXN-" + UUID.randomUUID();
			System.out.println("Payment authorized successfully");
			System.out.println("Transaction ID: " + transactionId);
			return new GatewayPaymentResponse(true, transactionId, null);
		}

		// Simulate bank decline
		if ("tok_declined".equals(token)) {

			String transactionId = "TXN-" + UUID.randomUUID();
			System.out.println("Payment declined by bank");
			return new GatewayPaymentResponse(false, transactionId, "INSUFFICIENT_FUNDS");
		}

		// Invalid token
		System.out.println("Invalid payment token");
		return new GatewayPaymentResponse(false, null, "INVALID_PAYMENT_TOKEN");
	}
}