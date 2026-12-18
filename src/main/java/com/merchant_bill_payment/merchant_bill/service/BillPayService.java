package com.merchant_bill_payment.merchant_bill.service;

import com.merchant_bill_payment.merchant_bill.dto.BillPayDtos.*;
import com.merchant_bill_payment.merchant_bill.model.*;
import com.merchant_bill_payment.merchant_bill.repository.*;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.*;

@Service
public class BillPayService {

    private static final Logger log = LoggerFactory.getLogger(BillPayService.class);

    private final AccountRepository accountRepo;
    private final PaymentTransactionRepository txRepo;
    private final String feeAccountNumber;
    private final BigDecimal feeAmount;

    public BillPayService(
            AccountRepository accountRepo,
            PaymentTransactionRepository txRepo,
            @Value("${app.fee.account-number}") String feeAccountNumber,
            @Value("${app.fee.amount}") BigDecimal feeAmount) {
        this.accountRepo = accountRepo;
        this.txRepo = txRepo;
        this.feeAccountNumber = feeAccountNumber;
        this.feeAmount = feeAmount;
    }

    @Transactional
    public Account registerAccount(RegisterAccountRequest req) {
        if (req.accountType() == AccountType.BANK_FEE) {
            throw new IllegalArgumentException("BANK_FEE account is reserved");
        }
        if (accountRepo.existsByAccountNumber(req.accountNumber())) {
            throw new IllegalArgumentException("Account already exists: " + req.accountNumber());
        }

        Account acc = new Account();
        acc.setAccountNumber(req.accountNumber().trim());
        acc.setName(req.name().trim());
        acc.setAccountType(req.accountType());
        acc.setBalance(req.openingBalance());

        Account saved = accountRepo.save(acc);
        log.info("Registered {} account {}", saved.getAccountType(), saved.getAccountNumber());
        return saved;
    }

    @Transactional
    public BillPaymentResponse payBill(BillPaymentRequest req) {
        Account customer = accountRepo.findByAccountNumber(req.customerAccount())
                .orElseThrow(() -> new NoSuchElementException("Customer account not found: " + req.customerAccount()));
        Account merchant = accountRepo.findByAccountNumber(req.merchantAccount())
                .orElseThrow(() -> new NoSuchElementException("Merchant account not found: " + req.merchantAccount()));
        Account feeAccount = accountRepo.findByAccountNumber(feeAccountNumber)
                .orElseThrow(() -> new IllegalStateException("Bank fee account missing: " + feeAccountNumber));

        if (customer.getAccountType() != AccountType.CUSTOMER) {
            throw new IllegalArgumentException("Source account must be a CUSTOMER account");
        }
        if (merchant.getAccountType() != AccountType.MERCHANT) {
            throw new IllegalArgumentException("Target account must be a MERCHANT account");
        }

        BigDecimal totalDebit = req.amount().add(feeAmount);
        if (customer.getBalance().compareTo(totalDebit) < 0) {
            throw new IllegalStateException("Insufficient balance for bill + KES 30 fee");
        }

        customer.setBalance(customer.getBalance().subtract(totalDebit));
        merchant.setBalance(merchant.getBalance().add(req.amount()));
        feeAccount.setBalance(feeAccount.getBalance().add(feeAmount));

        accountRepo.save(customer);
        accountRepo.save(merchant);
        accountRepo.save(feeAccount);

        String ref = "BILL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        PaymentTransaction tx = new PaymentTransaction();
        tx.setReference(ref);
        tx.setCustomerAccount(customer.getAccountNumber());
        tx.setMerchantAccount(merchant.getAccountNumber());
        tx.setBillAmount(req.amount());
        tx.setFeeAmount(feeAmount);
        tx.setTotalDebited(totalDebit);
        PaymentTransaction saved = txRepo.save(tx);

        log.info("Bill payment {} from {} to {} amount={} fee={}",
                ref, customer.getAccountNumber(), merchant.getAccountNumber(), req.amount(), feeAmount);

        return new BillPaymentResponse(
                saved.getReference(),
                saved.getCustomerAccount(),
                saved.getMerchantAccount(),
                saved.getBillAmount(),
                saved.getFeeAmount(),
                saved.getTotalDebited(),
                "COMPLETED",
                saved.getCreatedAt()
        );
    }

    public MiniStatementResponse miniStatement(String accountNumber) {
        Account customer = accountRepo.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new NoSuchElementException("Account not found: " + accountNumber));

        List<MiniStatementItem> recent = txRepo
                .findTop5ByCustomerAccountOrderByCreatedAtDesc(accountNumber)
                .stream()
                .map(t -> new MiniStatementItem(
                        t.getReference(),
                        t.getMerchantAccount(),
                        t.getBillAmount(),
                        t.getFeeAmount(),
                        t.getTotalDebited(),
                        t.getCreatedAt()
                ))
                .toList();

        NumberFormat kes = NumberFormat.getCurrencyInstance(new Locale("en", "KE"));
        return new MiniStatementResponse(
                customer.getAccountNumber(),
                customer.getName(),
                customer.getBalance(),
                kes.format(customer.getBalance()),
                recent
        );
    }
}