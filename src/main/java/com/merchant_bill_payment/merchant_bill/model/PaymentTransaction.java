package com.merchant_bill_payment.merchant_bill.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payment_transactions")
public class PaymentTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String reference;

    @Column(nullable = false)
    private String customerAccount;

    @Column(nullable = false)
    private String merchantAccount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal billAmount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal feeAmount;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalDebited;

    @Column(nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public String getCustomerAccount() { return customerAccount; }
    public void setCustomerAccount(String customerAccount) { this.customerAccount = customerAccount; }
    public String getMerchantAccount() { return merchantAccount; }
    public void setMerchantAccount(String merchantAccount) { this.merchantAccount = merchantAccount; }
    public BigDecimal getBillAmount() { return billAmount; }
    public void setBillAmount(BigDecimal billAmount) { this.billAmount = billAmount; }
    public BigDecimal getFeeAmount() { return feeAmount; }
    public void setFeeAmount(BigDecimal feeAmount) { this.feeAmount = feeAmount; }
    public BigDecimal getTotalDebited() { return totalDebited; }
    public void setTotalDebited(BigDecimal totalDebited) { this.totalDebited = totalDebited; }
    public Instant getCreatedAt() { return createdAt; }
}