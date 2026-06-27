// UnauthorizedAccessException.java
package com.banking.banking_management_system.exception;

public class UnauthorizedAccessException extends RuntimeException {
    public UnauthorizedAccessException(String message) {
        super(message);
    }
}