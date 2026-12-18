package com.merchant_bill_payment.merchant_bill.dto;

import com.merchant_bill_payment.merchant_bill.model.AccountType;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class BillPayDtos {

    public record RegisterAccountRequest(
            @NotBlank String accountNumber,
            @NotBlank String name,
            @NotNull AccountType accountType,
            @NotNull @DecimalMin("0.00") BigDecimal openingBalance
    ) {}

    public record BillPaymentRequest(
            @NotBlank String customerAccount,
            @NotBlank String merchantAccount,
            @NotNull @DecimalMin("0.01") BigDecimal amount
    ) {}

    public record BillPaymentResponse(
            String reference,
            String customerAccount,
            String merchantAccount,
            BigDecimal billAmount,
            BigDecimal feeAmount,
            BigDecimal totalDebited,
            String status,
            Instant timestamp
    ) {}

    public record MiniStatementItem(
            String reference,
            String merchantAccount,
            BigDecimal billAmount,
            BigDecimal feeAmount,
            BigDecimal totalDebited,
            Instant createdAt
    ) {}

    public record MiniStatementResponse(
            String accountNumber,
            String customerName,
            BigDecimal rawBalance,
            String formattedBalance,
            List<MiniStatementItem> lastFiveTransactions
    ) {}
}