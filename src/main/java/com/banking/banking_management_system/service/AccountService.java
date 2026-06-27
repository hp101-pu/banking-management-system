
package com.banking.banking_management_system.service;
import com.banking.banking_management_system.dto.AccountRequest;
import com.banking.banking_management_system.dto.AccountResponse;
import com.banking.banking_management_system.entity.Account;
import com.banking.banking_management_system.entity.User;
import com.banking.banking_management_system.exception.AccountNotFoundException;
import com.banking.banking_management_system.exception.UnauthorizedAccessException;
import com.banking.banking_management_system.exception.UserNotFoundException;
import com.banking.banking_management_system.repository.AccountRepository;
import com.banking.banking_management_system.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import com.banking.banking_management_system.constants.AppConstants;
import java.math.BigDecimal;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;

@Slf4j

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public AccountService(AccountRepository accountRepository, UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    public AccountResponse createAccount (AccountRequest request){
        log.info("Creating account for userId: {}", request.getUserId());
        User user = userRepository.findById(request.getUserId()).orElseThrow(()-> new UserNotFoundException(AppConstants.USER_NOT_FOUND));
        Account account = new Account();
        account.setUser(user);
        account.setAccountNumber(generateAccountNumber());
        account.setBalance((BigDecimal.ZERO));
        account.setAccountType(request.getAccountType());
        account.setStatus(Account.AccountStatus.ACTIVE);

        Account saved = accountRepository.save(account);
        log.info("Account created: {} for userId: {}", saved.getAccountNumber(), request.getUserId());
        return mapToResponse(saved);
        //mapToResponse is a private helper that converts the raw Account entity into a safe AccountResponse DTO
    }
    public AccountResponse getAccountById(Long id, String email){
        log.info("Fetching account {} requested by {}", id, email);
        Account account= accountRepository.findById(id).orElseThrow(()-> new AccountNotFoundException(AppConstants.ACCOUNT_NOT_FOUND));
        //Users can only see thier own accountdetails
        //admins can see any one s details
        boolean isOwner = account.getUser().getEmail().equals(email);
        boolean isAdmin = SecurityContextHolder.getContext()
                .getAuthentication()
                .getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        // what is does is that SecurityContextHolder.getContext.getAUthentication gives you the currently
        //authenticated user's full authenication object with which we can include thier authorities and check if its admin
        if (!isOwner && !isAdmin) {
            log.warn("Unauthorized access attempt on account {} by {}", id, email);
            throw new UnauthorizedAccessException(AppConstants.ACCESS_DENIED);
        }

        return mapToResponse(account);

    }
    // getting all acocunts for a user(only its own account)
    public List<AccountResponse> getAccountsByUser(String email){
        log.info("Fetching all accounts for user: {}", email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new UserNotFoundException(AppConstants.USER_NOT_FOUND));
        return accountRepository.findByUserId(user.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

    }

    // Get all accounts(only for admins)
    public List<AccountResponse> getAllAccounts(){
        log.info("Admin fetching all accounts");
        return accountRepository.findAll().stream().map(this::mapToResponse)
                .collect(Collectors.toList());

    }

    // DEPOSIT
    public AccountResponse deposit(Long accountId, BigDecimal amount) {
        log.info("Depositing {} into account {}", amount, accountId);
        Account account = accountRepository.findById(accountId)
                .orElseThrow(()-> new AccountNotFoundException(AppConstants.ACCOUNT_NOT_FOUND));

        account.setBalance(account.getBalance().add(amount));
        return mapToResponse(accountRepository.save(account));
    }
    public AccountResponse updateAccountStatus(Long accountId, Account.AccountStatus status) {
        log.info("Updating account {} status to {}", accountId, status);
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(AppConstants.ACCOUNT_NOT_FOUND));

        account.setStatus(status);
        return mapToResponse(accountRepository.save(account));
    }

    private String generateAccountNumber() {
        String accountNumber;
        do {
            accountNumber = AppConstants.ACCOUNT_NUMBER_PREFIX + (100000000 + new Random().nextInt(900000000));
        } while (accountRepository.existsByAccountNumber(accountNumber));
        return accountNumber;
    }
    private AccountResponse mapToResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getBalance(),
                account.getAccountType().name(),
                account.getStatus().name(),
                account.getUser().getFullName()
        );
    }

}