package com.bank.banking.controller;

import com.bank.banking.dto.TransactionResponse;
import com.bank.banking.service.TransactionService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/transfer")
    public String transfer(@RequestBody Map<String, String> request) {

        String fromAccount = request.get("fromAccount");
        String toAccount = request.get("toAccount");
        BigDecimal amount = new BigDecimal(request.get("amount"));

        return transactionService.transferMoney(fromAccount, toAccount, amount);
    }
    @PostMapping("/deposit")
    public String deposit(@RequestBody Map<String, String> request) {

        String accountNumber = request.get("accountNumber");
        BigDecimal amount = new BigDecimal(request.get("amount"));

        return transactionService.deposit(accountNumber, amount);
    }
    @GetMapping("/history/{accountNumber}")
    public List<TransactionResponse> getTransactionHistory(
            @PathVariable String accountNumber) {

        return transactionService.getTransactionHistory(accountNumber);
    }

    @GetMapping("/balance/{accountNumber}")
    public Map<String, Object> checkBalance(@PathVariable String accountNumber) {

        BigDecimal balance = transactionService.checkBalance(accountNumber);

        Map<String, Object> response = new HashMap<>();
        response.put("accountNumber", maskAccount(accountNumber));
        response.put("balance", balance);

        return response;
    }

    private String maskAccount(String accountNumber) {
        return accountNumber.substring(0, 3)
                + "******"
                + accountNumber.substring(accountNumber.length() - 3);
    }



}
