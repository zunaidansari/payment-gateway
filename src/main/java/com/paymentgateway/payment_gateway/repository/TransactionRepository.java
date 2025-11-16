package com.paymentgateway.payment_gateway.repository;


import com.paymentgateway.payment_gateway.domain.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, String> {
}
