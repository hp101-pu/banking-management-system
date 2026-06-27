package com.banking.banking_management_system.constants;
//it's just a single file holding fixed string/number values so they're not scattered as
// "magic strings" across multiple files.
public final class AppConstants {

    private AppConstants() {}

    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final int MAX_PAGE_SIZE = 50;

    public static final String ACCOUNT_NUMBER_PREFIX = "ACC";

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_USER = "USER";

    public static final String USER_NOT_FOUND = "User not found";
    public static final String ACCOUNT_NOT_FOUND = "Account not found";
    public static final String INSUFFICIENT_BALANCE = "Insufficient balance";
    public static final String EMAIL_ALREADY_EXISTS = "Email already registered";
    public static final String ACCESS_DENIED = "Access denied";
    public static final String ACCOUNT_NOT_ACTIVE = "Account is not active";
    public static final String INVALID_TRANSFER = "Cannot transfer to same account";

    public static final String REGISTER_SUCCESS = "User registered successfully";
    public static final String LOGIN_SUCCESS = "Login successful";
    public static final String ACCOUNT_CREATED = "Account created successfully";
    public static final String TRANSFER_SUCCESS = "Transfer successful";
    public static final String DEPOSIT_SUCCESS = "Deposit successful";
    public static final String WITHDRAWAL_SUCCESS = "Withdrawal successful";
}