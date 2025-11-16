package com.paymentgateway.payment_gateway.dto;


import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public class PaymentRequest {
    @NotBlank
    private String merchantId;

    @NotNull
    @Min(1)
    private Long amount;

    @NotBlank
    private String currency;

    // getters/setters
    public String getMerchantId() { return merchantId; }
    public void setMerchantId(String merchantId) { this.merchantId = merchantId; }

    public Long getAmount() { return amount; }
    public void setAmount(Long amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
}
