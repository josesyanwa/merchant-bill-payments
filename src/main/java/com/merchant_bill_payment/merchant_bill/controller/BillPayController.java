package com.merchant_bill_payment.merchant_bill.controller;

import com.merchant_bill_payment.merchant_bill.dto.BillPayDtos.*;
import com.merchant_bill_payment.merchant_bill.model.Account;
import com.merchant_bill_payment.merchant_bill.service.BillPayService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class BillPayController {

    private final BillPayService service;

    public BillPayController(BillPayService service) {
        this.service = service;
    }

    @PostMapping("/accounts")
    public ResponseEntity<Account> register(@Valid @RequestBody RegisterAccountRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.registerAccount(req));
    }

    @PostMapping("/payments/bill")
    public ResponseEntity<BillPaymentResponse> payBill(@Valid @RequestBody BillPaymentRequest req) {
        return ResponseEntity.ok(service.payBill(req));
    }

    @GetMapping("/accounts/{accountNumber}/mini-statement")
    public ResponseEntity<MiniStatementResponse> miniStatement(@PathVariable String accountNumber) {
        return ResponseEntity.ok(service.miniStatement(accountNumber));
    }
}