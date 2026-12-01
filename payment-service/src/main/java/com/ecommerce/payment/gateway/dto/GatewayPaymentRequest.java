package com.ecommerce.payment.gateway.dto;

import java.math.BigDecimal;

public class GatewayPaymentRequest {

	private Long orderId;
	private BigDecimal amount;
	private String currency;
	private String paymentToken;

	public GatewayPaymentRequest() {
	}

	public GatewayPaymentRequest(Long orderId, BigDecimal amount, String currency, String paymentToken) {

		this.orderId = orderId;
		this.amount = amount;
		this.currency = currency;
		this.paymentToken = paymentToken;
	}

	public Long getOrderId() {
		return orderId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public String getCurrency() {
		return currency;
	}

	public String getPaymentToken() {
		return paymentToken;
	}
}