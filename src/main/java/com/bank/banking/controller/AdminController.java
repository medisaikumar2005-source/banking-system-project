package com.bank.banking.controller;

import com.bank.banking.entity.Account;
import com.bank.banking.repository.AccountRepository;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AccountRepository accountRepository;

    public AdminController(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @PutMapping("/approve/{accountNumber}")
    public String approveAccount(@PathVariable String accountNumber) {

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        account.setStatus("ACTIVE");
        accountRepository.save(account);

        return "Account approved successfully";
    }
}
