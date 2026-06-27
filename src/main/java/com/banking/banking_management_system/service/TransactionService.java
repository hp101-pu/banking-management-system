package com.banking.banking_management_system.service;

import com.banking.banking_management_system.constants.AppConstants;
import com.banking.banking_management_system.dto.TransactionResponse;
import com.banking.banking_management_system.dto.TransferRequest;
import com.banking.banking_management_system.entity.Account;
import com.banking.banking_management_system.entity.Transaction;
import com.banking.banking_management_system.exception.AccountNotFoundException;
import com.banking.banking_management_system.exception.InsufficientBalanceException;
import com.banking.banking_management_system.exception.UnauthorizedAccessException;
import com.banking.banking_management_system.repository.AccountRepository;
import com.banking.banking_management_system.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service

public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;

    public TransactionService(TransactionRepository transactionRepository,
                              AccountRepository accountRepository) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
    }

    // THE STAR OF THE SHOW 🌟
    @Transactional
    public TransactionResponse transfer(TransferRequest request,
                                        String email) {
        log.info("Transfer initiated by {} from {} to {} amount {}",
                email, request.getSourceAccountNumber(), request.getTargetAccountNumber(), request.getAmount());
        // Add at the top of transfer(), before fetching accounts:
        if (request.getSourceAccountNumber().equals(request.getTargetAccountNumber())) {
            throw new UnauthorizedAccessException(AppConstants.INVALID_TRANSFER);
        }
        // fetch source account
        Account source = accountRepository
                .findByAccountNumber(request.getSourceAccountNumber())
                .orElseThrow(() -> new AccountNotFoundException(
                        "Source account not found"));

        // fetch target account
        Account target = accountRepository
                .findByAccountNumber(request.getTargetAccountNumber())
                .orElseThrow(() -> new AccountNotFoundException(
                        "Target account not found"));

        // check source account belongs to logged in user
        if (!source.getUser().getEmail().equals(email)) {
            log.warn("Unauthorized transfer attempt: {} tried to transfer from account {} they don't own",
                    email, source.getAccountNumber());
            throw new UnauthorizedAccessException(
                    "You can only transfer from your own account");
        }

        // check source account is active
        if (source.getStatus() != Account.AccountStatus.ACTIVE) {
            log.warn("Transfer blocked - source account {} is not active", source.getAccountNumber());
            throw new UnauthorizedAccessException(AppConstants.ACCOUNT_NOT_ACTIVE);
        }

        // check sufficient balance
        if (source.getBalance().compareTo(request.getAmount()) < 0) {
            log.warn("Transfer blocked - insufficient balance in account {}", source.getAccountNumber());
            throw new InsufficientBalanceException(AppConstants.INSUFFICIENT_BALANCE);
        }

        // DEBIT source account
        source.setBalance(source.getBalance()
                .subtract(request.getAmount()));

        // CREDIT target account
        target.setBalance(target.getBalance()
                .add(request.getAmount()));

        // save both accounts
        accountRepository.save(source);
        accountRepository.save(target);

        // record the transaction
        Transaction transaction = new Transaction();
        transaction.setSourceAccount(source);
        transaction.setTargetAccount(target);
        transaction.setAmount(request.getAmount());
        transaction.setType(Transaction.TransactionType.TRANSFER);
        transaction.setStatus(Transaction.TransactionStatus.SUCCESS);
        transaction.setDescription(request.getDescription());

        Transaction saved = transactionRepository.save(transaction);
        log.info("Transfer successful: transactionId={}, {} -> {}, amount={}",
                saved.getId(), source.getAccountNumber(), target.getAccountNumber(), request.getAmount());
        return mapToResponse(saved);
    }

    // DEPOSIT
    @Transactional
    public TransactionResponse deposit(Long accountId,
                                       BigDecimal amount) {
        log.info("Deposit of {} into account {}", amount, accountId);
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(
                        AppConstants.ACCOUNT_NOT_FOUND));

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        Transaction transaction = new Transaction();
        transaction.setTargetAccount(account);
        transaction.setAmount(amount);
        transaction.setType(Transaction.TransactionType.DEPOSIT);
        transaction.setStatus(Transaction.TransactionStatus.SUCCESS);

        return mapToResponse(transactionRepository.save(transaction));
    }

    // WITHDRAWAL
    @Transactional
    public TransactionResponse withdraw(Long accountId,
                                        BigDecimal amount) {
        log.info("Withdrawal of {} from account {}", amount, accountId);
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Account not found"));

        if (account.getBalance().compareTo(amount) < 0) {
            log.warn("Withdrawal blocked - insufficient balance in account {}", accountId);
            throw new InsufficientBalanceException(AppConstants.INSUFFICIENT_BALANCE);
        }

        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        Transaction transaction = new Transaction();
        transaction.setSourceAccount(account);
        transaction.setAmount(amount);
        transaction.setType(Transaction.TransactionType.WITHDRAWAL);
        transaction.setStatus(Transaction.TransactionStatus.SUCCESS);

        return mapToResponse(transactionRepository.save(transaction));
    }

    // GET TRANSACTION HISTORY (PAGINATED)
    public Page<TransactionResponse> getTransactionHistory(
            Long accountId, int page, int size) {

        Pageable pageable = PageRequest.of(
                page, size, Sort.by("timestamp").descending());

        return transactionRepository
                .findBySourceAccountIdOrTargetAccountId(
                        accountId, accountId, pageable)
                .map(this::mapToResponse);
    }

    // HELPER: entity → DTO
    private TransactionResponse mapToResponse(Transaction t) {
        return new TransactionResponse(
                t.getId(),
                t.getSourceAccount() != null ?
                        t.getSourceAccount().getAccountNumber() : null,
                t.getTargetAccount() != null ?
                        t.getTargetAccount().getAccountNumber() : null,
                t.getAmount(),
                t.getType().name(),
                t.getStatus().name(),
                t.getTimestamp(),
                t.getDescription()
        );
    }
}
//We use BigDecimal for all monetary values because double has floating point precision issues
// — 0.1 + 0.2 in double gives 0.30000000000000004, which is unacceptable in financial calculations.
// BigDecimal provides exact decimal arithmetic, and since it's an object, arithmetic is done via methods
// like .add() and .subtract() rather than operators.