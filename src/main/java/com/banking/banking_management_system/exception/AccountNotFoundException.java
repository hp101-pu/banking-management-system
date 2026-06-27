// AccountNotFoundException.java
package com.banking.banking_management_system.exception;

public class AccountNotFoundException extends RuntimeException {
    public AccountNotFoundException(String message) {
        super(message);
    }
}