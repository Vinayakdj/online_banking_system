package com.example.banking_sys.dto;


import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class AdminStatsResponse {
    private long totalCustomers;
    private BigDecimal totalAUM;
    private long totalAccounts;
}
