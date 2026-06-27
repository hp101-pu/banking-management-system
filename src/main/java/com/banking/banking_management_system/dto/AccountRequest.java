
package com.banking.banking_management_system.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import com.banking.banking_management_system.entity.Account;

@Data
public class AccountRequest {

    @NotNull(message = "Account type is required")
    private Account.AccountType accountType;

    @NotNull(message = "User ID is required")
    private Long userId;
}