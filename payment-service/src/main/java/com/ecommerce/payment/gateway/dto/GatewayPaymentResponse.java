package com.ecommerce.payment.gateway.dto;

public class GatewayPaymentResponse {

    private boolean success;
    private String transactionId;
    private String failureReason;

    public GatewayPaymentResponse() {
    }

    public GatewayPaymentResponse(
            boolean success,
            String transactionId,
            String failureReason) {

        this.success = success;
        this.transactionId = transactionId;
        this.failureReason = failureReason;
    }

    public boolean isSuccess() {
        return success;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getFailureReason() {
        return failureReason;
    }
}