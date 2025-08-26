package com.example.banking_sys.controller;


import com.example.banking_sys.dto.*;
import com.example.banking_sys.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
@PreAuthorize("hasRole('USER')")
public class UserController {

    private final AccountService accountService;

    @PostMapping("/account")
    public ResponseEntity<AccountResponse> createAccount(@Valid @RequestBody AccountRequest request) {
        AccountResponse response = accountService.createAccount(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/account")
    public ResponseEntity<AccountResponse> getMyAccount() {
        AccountResponse response = accountService.getMyAccount();
        return ResponseEntity.ok(response);
    }

    @PutMapping("/account/add-balance")
    public ResponseEntity<AccountResponse> addBalance(@Valid @RequestBody BalanceUpdateRequest request) {
        AccountResponse response = accountService.addBalance(request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/account/subtract-balance")
    public ResponseEntity<AccountResponse> subtractBalance(@Valid @RequestBody BalanceUpdateRequest request) {
        AccountResponse response = accountService.subtractBalance(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/transfer")
    public ResponseEntity<String> transferMoney(@Valid @RequestBody TransferRequest request) {
        String message = accountService.transferMoney(request);
        return ResponseEntity.ok(message);
    }

    @DeleteMapping("/account")
    public ResponseEntity<String> deleteMyAccount() {
        String message = accountService.deleteMyAccount();
        return ResponseEntity.ok(message);
    }
}
