package com.merchant_bill_payment.merchant_bill.config;

import com.merchant_bill_payment.merchant_bill.model.*;
import com.merchant_bill_payment.merchant_bill.repository.AccountRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.*;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedFeeAccount(
            AccountRepository repo,
            @Value("${app.fee.account-number}") String feeAccountNo) {
        return args -> {
            if (!repo.existsByAccountNumber(feeAccountNo)) {
                Account fee = new Account();
                fee.setAccountNumber(feeAccountNo);
                fee.setName("Bank Fee Account");
                fee.setAccountType(AccountType.BANK_FEE);
                fee.setBalance(BigDecimal.ZERO);
                repo.save(fee);
            }
        };
    }
}