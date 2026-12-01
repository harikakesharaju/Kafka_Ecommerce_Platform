package com.ecommerce.payment.gateway;

import com.ecommerce.payment.gateway.dto.GatewayPaymentRequest;
import com.ecommerce.payment.gateway.dto.GatewayPaymentResponse;

public interface PaymentGateway {

    GatewayPaymentResponse processPayment(
            GatewayPaymentRequest request);
}