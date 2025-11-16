package com.paymentgateway.payment_gateway.controller;

import com.paymentgateway.payment_gateway.dto.PaymentRequest;
import com.paymentgateway.payment_gateway.dto.PaymentResponse;
import com.paymentgateway.payment_gateway.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/payments")
@Validated
public class PaymentController {
    private final PaymentService paymentService;
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> create(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody PaymentRequest req) {
        PaymentResponse resp = paymentService.createPayment(req, idempotencyKey);
        return ResponseEntity.ok(resp);
    }

    @PutMapping("/{transactionId}/capture")
    public ResponseEntity<PaymentResponse> capture(@PathVariable String transactionId,
                                                   @RequestParam(value = "amount", required = false) Long amount) {
        PaymentResponse resp = paymentService.capture(transactionId, amount);
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/{transactionId}/refund")
    public ResponseEntity<PaymentResponse> refund(@PathVariable String transactionId,
                                                  @RequestParam("amount") Long amount) {
        PaymentResponse resp = paymentService.refund(transactionId, amount);
        return ResponseEntity.ok(resp);
    }
}
