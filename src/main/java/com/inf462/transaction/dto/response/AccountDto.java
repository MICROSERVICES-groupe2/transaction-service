package com.inf462.transaction.dto.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AccountDto {
    private String id;
    private BigDecimal solde;
    private BigDecimal plafondDepot;
    private BigDecimal plafondRetrait;
    // other fields if needed
}
