package com.merchant_bill_payment.merchant_bill.repository;

import com.merchant_bill_payment.merchant_bill.model.PaymentTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentTransactionRepository extends JpaRepository<PaymentTransaction, Long> {
    List<PaymentTransaction> findTop5ByCustomerAccountOrderByCreatedAtDesc(String customerAccount);
}