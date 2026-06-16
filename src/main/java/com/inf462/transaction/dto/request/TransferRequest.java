package com.inf462.transaction.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransferRequest {
    @NotBlank
    private String sourceAccountId;
    
    @NotBlank
    private String destinationAccountId;
    
    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal montant;
    
    @NotBlank
    private String operatorId;
    
    private String description;
}
