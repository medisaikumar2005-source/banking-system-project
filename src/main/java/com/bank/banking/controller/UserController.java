package com.bank.banking.controller;

import com.bank.banking.entity.Account;
import com.bank.banking.entity.User;
import com.bank.banking.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Register endpoint
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        String name = body.get("name");
        String email = body.get("email");
        String password = body.get("password");
        System.out.println("REGISTER BODY = " + body);


        try {
            User user = userService.registerUser(name, email, password);
            Account account = userService.getAccount(user);

            Map<String, Object> response = new HashMap<>();
            response.put("name", user.getFullName());
            response.put("email", user.getEmail());
            response.put("accountNumber", account.getAccountNumber());
            response.put("status", account.getStatus());
            response.put("balance", account.getBalance());

            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Login endpoint
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {

        User user = userService.loginUser(
                body.get("email"),
                body.get("password")
        );

        // 🔥 RE-FETCH ACCOUNT AFTER LOGIN
        Account account = userService.getAccount(user);

        Map<String, Object> response = new HashMap<>();
        response.put("name", user.getFullName());
        response.put("email", user.getEmail());
        response.put("accountNumber", account.getAccountNumber());
        response.put("status", account.getStatus());
        response.put("balance", account.getBalance());

        return ResponseEntity.ok(response);
    }

}
