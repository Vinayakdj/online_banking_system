package com.example.banking_sys.dto;



import com.example.banking_sys.entity.Account;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AccountResponse {
    private Long accountId;
    private Account.AccountType accountType;
    private BigDecimal balance;
    private String username;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
