package com.example.banking_sys.service;


import com.example.banking_sys.dto.*;
import com.example.banking_sys.entity.Account;
import com.example.banking_sys.entity.Transaction;
import com.example.banking_sys.entity.User;
import com.example.banking_sys.exception.BadRequestException;
import com.example.banking_sys.exception.ResourceNotFoundException;
import com.example.banking_sys.repository.AccountRepository;
import com.example.banking_sys.repository.TransactionRepository;
import com.example.banking_sys.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;

    @Transactional
    public AccountResponse createAccount(AccountRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (accountRepository.existsByUserId(user.getId())) {
            throw new BadRequestException("User already has an account");
        }

        Account account = new Account();
        account.setUser(user);
        account.setAccountType(request.getAccountType());
        account.setBalance(request.getInitialBalance());

        Account savedAccount = accountRepository.save(account);

        // Create initial deposit transaction if balance > 0
        if (request.getInitialBalance().compareTo(BigDecimal.ZERO) > 0) {
            Transaction transaction = new Transaction();
            transaction.setToAccount(savedAccount);
            transaction.setAmount(request.getInitialBalance());
            transaction.setTransactionType(Transaction.TransactionType.DEPOSIT);
            transaction.setDescription("Initial deposit");
            transactionRepository.save(transaction);
        }

        return mapToAccountResponse(savedAccount);
    }

    public AccountResponse getMyAccount() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Account account = accountRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        return mapToAccountResponse(account);
    }

    @Transactional
    public AccountResponse addBalance(BalanceUpdateRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Account account = accountRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        account.setBalance(account.getBalance().add(request.getAmount()));
        Account savedAccount = accountRepository.save(account);

        // Create deposit transaction
        Transaction transaction = new Transaction();
        transaction.setToAccount(savedAccount);
        transaction.setAmount(request.getAmount());
        transaction.setTransactionType(Transaction.TransactionType.DEPOSIT);
        transaction.setDescription(request.getDescription() != null ? request.getDescription() : "Balance addition");
        transactionRepository.save(transaction);

        return mapToAccountResponse(savedAccount);
    }

    @Transactional
    public AccountResponse subtractBalance(BalanceUpdateRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Account account = accountRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BadRequestException("Insufficient balance");
        }

        account.setBalance(account.getBalance().subtract(request.getAmount()));
        Account savedAccount = accountRepository.save(account);

        // Create withdrawal transaction
        Transaction transaction = new Transaction();
        transaction.setFromAccount(savedAccount);
        transaction.setAmount(request.getAmount());
        transaction.setTransactionType(Transaction.TransactionType.WITHDRAWAL);
        transaction.setDescription(request.getDescription() != null ? request.getDescription() : "Balance subtraction");
        transactionRepository.save(transaction);

        return mapToAccountResponse(savedAccount);
    }

    @Transactional
    public String transferMoney(TransferRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Account fromAccount = accountRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Source account not found"));

        Account toAccount = accountRepository.findById(request.getToAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Target account not found"));

        if (fromAccount.getAccountId().equals(toAccount.getAccountId())) {
            throw new BadRequestException("Cannot transfer to the same account");
        }

        if (fromAccount.getBalance().compareTo(request.getAmount()) < 0) {
            throw new BadRequestException("Insufficient balance");
        }

        // Update balances
        fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
        toAccount.setBalance(toAccount.getBalance().add(request.getAmount()));

        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        // Create transfer transaction
        Transaction transaction = new Transaction();
        transaction.setFromAccount(fromAccount);
        transaction.setToAccount(toAccount);
        transaction.setAmount(request.getAmount());
        transaction.setTransactionType(Transaction.TransactionType.TRANSFER);
        transaction.setDescription(request.getDescription() != null ? request.getDescription() : "Money transfer");
        transactionRepository.save(transaction);

        return "Transfer completed successfully";
    }

    @Transactional
    public String deleteMyAccount() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Account account = accountRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

        if (account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new BadRequestException("Cannot delete account with positive balance. Please withdraw all funds first.");
        }

        accountRepository.delete(account);
        return "Account deleted successfully";
    }

    // Admin methods
    public List<AccountResponse> getAllAccounts() {
        return accountRepository.findAll().stream()
                .map(this::mapToAccountResponse)
                .collect(Collectors.toList());
    }

    public AdminStatsResponse getAdminStats() {
        long totalCustomers = userRepository.countCustomers();
        BigDecimal totalAUM = accountRepository.getTotalAUM();
        long totalAccounts = accountRepository.count();

        return new AdminStatsResponse(totalCustomers, totalAUM != null ? totalAUM : BigDecimal.ZERO, totalAccounts);
    }

    private AccountResponse mapToAccountResponse(Account account) {
        AccountResponse response = new AccountResponse();
        response.setAccountId(account.getAccountId());
        response.setAccountType(account.getAccountType());
        response.setBalance(account.getBalance());
        response.setUsername(account.getUser().getUsername());
        response.setCreatedAt(account.getCreatedAt());
        response.setUpdatedAt(account.getUpdatedAt());
        return response;
    }
}
