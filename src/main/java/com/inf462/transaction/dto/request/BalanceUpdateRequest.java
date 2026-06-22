package com.inf462.transaction.dto.request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BalanceUpdateRequest {
    private BigDecimal montant;
    private String type;
}
