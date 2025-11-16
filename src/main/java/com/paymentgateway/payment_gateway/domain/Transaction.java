package com.paymentgateway.payment_gateway.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "transactions")
public class Transaction {
    @Id
    private String id;

    private String merchantId;
    private Long amount;       // in smallest currency unit (e.g., paisa)
    private String currency;

    private Long authorizedAmount;
    private Long capturedAmount;
    private Long refundedAmount;

    @Enumerated(EnumType.STRING)
    private Status status;

    private Instant createdAt;

    public enum Status { PENDING, AUTHORIZED, CAPTURED, REFUNDED, FAILED }

    // getters and setters (generate or use Lombok)
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getMerchantId() { return merchantId; }
    public void setMerchantId(String merchantId) { this.merchantId = merchantId; }

    public Long getAmount() { return amount; }
    public void setAmount(Long amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public Long getAuthorizedAmount() { return authorizedAmount; }
    public void setAuthorizedAmount(Long authorizedAmount) { this.authorizedAmount = authorizedAmount; }

    public Long getCapturedAmount() { return capturedAmount; }
    public void setCapturedAmount(Long capturedAmount) { this.capturedAmount = capturedAmount; }

    public Long getRefundedAmount() { return refundedAmount; }
    public void setRefundedAmount(Long refundedAmount) { this.refundedAmount = refundedAmount; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}

