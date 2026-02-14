package com.bank.banking.service;

import com.bank.banking.entity.Account;
import com.bank.banking.entity.User;
import com.bank.banking.repository.AccountRepository;
import com.bank.banking.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;

    public UserService(UserRepository userRepository,
                       AccountRepository accountRepository) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
    }

    // Register user -> account status PENDING
    public User registerUser(String name, String email, String password) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        User user = new User();
        user.setFullName(name);
        user.setEmail(email);
        user.setPassword(password);
        user.setRole("User");
        user.setApproved(true);
        userRepository.save(user);

        // Create account with PENDING status and zero balance
        Account account = new Account();
        account.setUser(user);
        account.setAccountNumber("ACC" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 12));
        account.setBalance(BigDecimal.ZERO);
        account.setStatus("PENDING");
        accountRepository.save(account);

        return user;
    }

    // Login user -> activate account if pending
    public User loginUser(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("Invalid credentials");
        }

        Account account = accountRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        // Activate account if pending
        if (account.getStatus().equals("PENDING")) {
            account.setStatus("ACTIVE");
            accountRepository.save(account);
        }

        return user;
    }

    // Fetch account info
    public Account getAccount(User user) {
        return accountRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Account not found"));
    }
}
