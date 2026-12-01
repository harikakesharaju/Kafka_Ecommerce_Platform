
package com.ecommerce.inventory.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class InventoryReservedEvent {

    private Long orderId;
    private String status;
    private LocalDateTime reservedAt;
    private Long customerId;
    private BigDecimal amount;

    public Long getCustomerId() {
		return customerId;
	}

	public void setCustomerId(Long customerId) {
		this.customerId = customerId;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public InventoryReservedEvent() {
    }

    public InventoryReservedEvent(Long orderId, Long customerId,BigDecimal amt,String status,
                                  LocalDateTime reservedAt) {
        this.orderId = orderId;
        this.status = status;
        this.reservedAt = reservedAt;
        this.amount=amt;
        this.customerId=customerId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getReservedAt() {
        return reservedAt;
    }

    public void setReservedAt(LocalDateTime reservedAt) {
        this.reservedAt = reservedAt;
    }
}
