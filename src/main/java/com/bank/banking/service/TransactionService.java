
package com.bank.banking.service;

import com.bank.banking.dto.TransactionResponse;
import com.bank.banking.entity.Account;
import com.bank.banking.entity.Transaction;
import com.bank.banking.repository.AccountRepository;
import com.bank.banking.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TransactionService {

    private static final BigDecimal DAILY_LIMIT = new BigDecimal("50000");


    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public TransactionService(AccountRepository accountRepository,
                              TransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }


    @Transactional
    public String transferMoney(String fromAccount,
                                String toAccount,
                                BigDecimal amount) {

        if (fromAccount.equals(toAccount)) {
            throw new RuntimeException("Sender and receiver account cannot be same");
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Transfer amount must be greater than zero");
        }

        Account sender = accountRepository.findByAccountNumber(fromAccount)
                .orElseThrow(() -> new RuntimeException("Sender account not found"));

        Account receiver = accountRepository.findByAccountNumber(toAccount)
                .orElseThrow(() -> new RuntimeException("Receiver account not found"));

        if (!sender.getStatus().equals("ACTIVE")) {
            throw new RuntimeException("Sender account is not active");
        }

        if (!receiver.getStatus().equals("ACTIVE")) {
            throw new RuntimeException("Receiver account is not active");
        }

        BigDecimal todayTotal =
                transactionRepository.getTodayTransferTotal(fromAccount);

        if (todayTotal.add(amount).compareTo(DAILY_LIMIT) > 0) {
            throw new RuntimeException("Daily transfer limit exceeded");
        }

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));

        accountRepository.save(sender);
        accountRepository.save(receiver);

        Transaction transaction = new Transaction();
        transaction.setFromAccount(fromAccount);
        transaction.setToAccount(toAccount);
        transaction.setAmount(amount);
        transaction.setTransactionTime(LocalDateTime.now());
        transaction.setStatus("SUCCESS");

        transactionRepository.save(transaction);

        return "Transfer successful";
    }

    //to deposit money
    @Transactional
    public String deposit(String accountNumber, BigDecimal amount) {

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Deposit amount must be greater than zero");
        }

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        Transaction transaction = new Transaction();
        transaction.setFromAccount("CASH");
        transaction.setToAccount(accountNumber);
        transaction.setAmount(amount);
        transaction.setTransactionTime(LocalDateTime.now());
        transaction.setStatus("SUCCESS");

        transactionRepository.save(transaction);

        return "Deposit successful";
    }
    public List<TransactionResponse> getTransactionHistory(String accountNumber) {

        List<Transaction> transactions =
                transactionRepository.findByFromAccountOrToAccountOrderByTransactionTimeDesc(
                        accountNumber, accountNumber);

        return transactions.stream().map(tx -> {
            TransactionResponse response = new TransactionResponse();

            response.setFromAccount(maskAccountNumber(tx.getFromAccount()));
            response.setToAccount(maskAccountNumber(tx.getToAccount()));
            response.setAmount(tx.getAmount());
            response.setTransactionTime(tx.getTransactionTime());
            response.setStatus(tx.getStatus());

            return response;
        }).toList();
    }



    public BigDecimal checkBalance(String accountNumber) {

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (!account.getStatus().equals("ACTIVE")) {
            throw new RuntimeException("Account is not active");
        }

        return account.getBalance();
    }

    private String maskAccountNumber(String accountNumber) {
        if (accountNumber.length() <= 4) {
            return "****";
        }
        return accountNumber.substring(0, 3)
                + "******"
                + accountNumber.substring(accountNumber.length() - 3);
    }


}
