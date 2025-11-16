package com.paymentgateway.payment_gateway.service;

import com.paymentgateway.payment_gateway.domain.IdempotencyKey;
import com.paymentgateway.payment_gateway.domain.Transaction;
import com.paymentgateway.payment_gateway.dto.PaymentRequest;
import com.paymentgateway.payment_gateway.dto.PaymentResponse;
import com.paymentgateway.payment_gateway.repository.IdempotencyKeyRepository;
import com.paymentgateway.payment_gateway.repository.TransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class PaymentService {
    private final TransactionRepository txRepo;
    private final IdempotencyKeyRepository idempRepo;

    public PaymentService(TransactionRepository txRepo, IdempotencyKeyRepository idempRepo) {
        this.txRepo = txRepo;
        this.idempRepo = idempRepo;
    }

    @Transactional
    public PaymentResponse createPayment(PaymentRequest req, String idempotencyKey) {
        // simple idempotency: if key exists and has txId -> return existing transaction
        if (idempotencyKey != null && !idempotencyKey.trim().isEmpty()) {
            Optional<IdempotencyKey> found = idempRepo.findByKeyValue(idempotencyKey);
            if (found.isPresent() && found.get().getTransactionId() != null) {
                Transaction t = txRepo.findById(found.get().getTransactionId()).orElse(null);
                if (t != null) {
                    return toResponse(t);
                }
            }
        }

        Transaction tx = new Transaction();
        tx.setId(UUID.randomUUID().toString());
        tx.setMerchantId(req.getMerchantId());
        tx.setAmount(req.getAmount());
        tx.setCurrency(req.getCurrency());
        tx.setStatus(Transaction.Status.PENDING);
        tx.setCreatedAt(Instant.now());
        tx = txRepo.save(tx);

        // save idempotency mapping (best-effort; unique constraint helps but we skip try/catch for simplicity)
        if (idempotencyKey != null && !idempotencyKey.trim().isEmpty()) {
            IdempotencyKey ik = new IdempotencyKey();
            ik.setKeyValue(idempotencyKey);
            ik.setTransactionId(tx.getId());
            ik.setCreatedAt(Instant.now());
            try {
                idempRepo.save(ik);
            } catch (Exception ex) {
                // ignore duplicate key race in this simple version
            }
        }

        return toResponse(tx);
    }

    @Transactional
    public PaymentResponse capture(String transactionId, Long amountToCapture) {
        Transaction tx = txRepo.findById(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("tx not found"));

        if (tx.getStatus() != Transaction.Status.AUTHORIZED && tx.getStatus() != Transaction.Status.PENDING) {
            throw new IllegalStateException("cannot capture tx in state: " + tx.getStatus());
        }
        long authorized = tx.getAuthorizedAmount() == null ? tx.getAmount() : tx.getAuthorizedAmount();
        long prevCaptured = tx.getCapturedAmount() == null ? 0L : tx.getCapturedAmount();
        long remaining = authorized - prevCaptured;
        long capture = (amountToCapture == null || amountToCapture == 0) ? remaining : Math.min(remaining, amountToCapture);
        if (capture <= 0) throw new IllegalArgumentException("nothing to capture");

        tx.setCapturedAmount(prevCaptured + capture);
        if (tx.getCapturedAmount() >= authorized) {
            tx.setStatus(Transaction.Status.CAPTURED);
        } else {
            tx.setStatus(Transaction.Status.AUTHORIZED);
        }
        txRepo.save(tx);
        return toResponse(tx);
    }

    @Transactional
    public PaymentResponse refund(String transactionId, Long amountToRefund) {
        Transaction tx = txRepo.findById(transactionId)
                .orElseThrow(() -> new IllegalArgumentException("tx not found"));

        Long captured = tx.getCapturedAmount();
        if (captured == null || captured == 0) throw new IllegalStateException("tx not captured");

        long prevRefunded = tx.getRefundedAmount() == null ? 0L : tx.getRefundedAmount();
        long refundable = captured - prevRefunded;
        if (amountToRefund <= 0 || amountToRefund > refundable) throw new IllegalArgumentException("invalid refund");

        tx.setRefundedAmount(prevRefunded + amountToRefund);
        if (tx.getRefundedAmount() >= captured) {
            tx.setStatus(Transaction.Status.REFUNDED);
        }
        txRepo.save(tx);
        return toResponse(tx);
    }

    // small helper to build response
    private PaymentResponse toResponse(Transaction t) {
        PaymentResponse r = new PaymentResponse();
        r.setTransactionId(t.getId());
        r.setStatus(t.getStatus().name());
        r.setAmount(t.getAmount());
        r.setCurrency(t.getCurrency());
        r.setCreatedAt(t.getCreatedAt());
        return r;
    }
}

