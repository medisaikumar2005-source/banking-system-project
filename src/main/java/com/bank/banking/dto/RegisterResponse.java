package com.bank.banking.dto;

public class RegisterResponse {

    private String message;
    private String accountNumber;

    public RegisterResponse(String message, String accountNumber) {
        this.message = message;
        this.accountNumber = accountNumber;
    }

    public String getMessage() {
        return message;
    }

    public String getAccountNumber() {
        return accountNumber;
    }
}
