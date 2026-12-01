
package com.ecommerce.payment.service;

import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ecommerce.payment.dto.PaymentRequest;
import com.ecommerce.payment.entity.Payment;
import com.ecommerce.payment.entity.PaymentMethod;
import com.ecommerce.payment.entity.PaymentStatus;
import com.ecommerce.payment.gateway.PaymentGateway;
import com.ecommerce.payment.gateway.dto.GatewayPaymentRequest;
import com.ecommerce.payment.gateway.dto.GatewayPaymentResponse;
import com.ecommerce.payment.repository.PaymentRepository;

@Service
public class PaymentService {

	private final PaymentRepository paymentRepository;
	private final PaymentGateway paymentGateway;

	public PaymentService(PaymentRepository paymentRepository, PaymentGateway paymentGateway) {

		this.paymentRepository = paymentRepository;
		this.paymentGateway = paymentGateway;
	}

	@Transactional
	public Payment createPaymentIntent(PaymentRequest request) {

		// Idempotency check
		Optional<Payment> existingPayment = paymentRepository.findByIdempotencyKey(request.getIdempotencyKey());

		if (existingPayment.isPresent()) {
			return existingPayment.get();
		}

		// One payment per order for our current design
		if (paymentRepository.existsByOrderId(request.getOrderId())) {
			throw new IllegalStateException("Payment already exists for order: " + request.getOrderId());
		}

		PaymentMethod paymentMethod;
		try {
			paymentMethod = PaymentMethod.valueOf(request.getPaymentMethod().toUpperCase());
		} catch (IllegalArgumentException ex) {
			throw new IllegalArgumentException("Invalid payment method");
		}

		Payment payment = new Payment();
		payment.setOrderId(request.getOrderId());
		payment.setCustomerId(request.getCustomerId());
		payment.setAmount(request.getAmount());
		payment.setCurrency(request.getCurrency());
		payment.setPaymentMethod(paymentMethod);
		payment.setIdempotencyKey(request.getIdempotencyKey());
		payment.setStatus(PaymentStatus.CREATED);
		return paymentRepository.save(payment);
	}

	@Transactional
	public Payment executePayment(Long paymentId, String paymentToken) {

		// 1. Fetch payment from database
		Payment payment = paymentRepository.findById(paymentId)
				.orElseThrow(() -> new IllegalArgumentException("Payment not found: " + paymentId));

		// 2. Prevent duplicate gateway calls
		if (payment.getStatus() == PaymentStatus.SUCCESS || payment.getStatus() == PaymentStatus.FAILED) {
			return payment;
		}

		// 3. Only CREATED payments can be executed
		if (payment.getStatus() != PaymentStatus.CREATED) {
			throw new IllegalStateException("Payment cannot be executed in status: " + payment.getStatus());
		}

		// 4. Mark payment as PROCESSING
		payment.setStatus(PaymentStatus.PROCESSING);
		paymentRepository.save(payment);

		// 5. Prepare gateway request
		GatewayPaymentRequest gatewayRequest = new GatewayPaymentRequest(payment.getOrderId(), payment.getAmount(),
				payment.getCurrency(), paymentToken);

		// 6. Call simulated payment gateway
		GatewayPaymentResponse gatewayResponse = paymentGateway.processPayment(gatewayRequest);

		// 7. Update payment based on gateway response
		if (gatewayResponse.isSuccess()) {
			payment.setStatus(PaymentStatus.SUCCESS);
			payment.setGatewayTransactionId(gatewayResponse.getTransactionId());

		} else {
			payment.setStatus(PaymentStatus.FAILED);
			payment.setGatewayTransactionId(gatewayResponse.getTransactionId());
			payment.setFailureReason(gatewayResponse.getFailureReason());
		}

		// 8. Save final payment status
		return paymentRepository.save(payment);
	}
}
