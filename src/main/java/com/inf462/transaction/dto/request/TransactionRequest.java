package com.inf462.transaction.dto.request;

import com.inf462.transaction.model.enums.TransactionType;
import lombok.Data;
import java.math.BigDecimal;
import java.util.UUID;

@Data
public class TransactionRequest {
    private UUID accountId;
    private TransactionType type;
    private BigDecimal montant;
    private String devise;
    private String operatorId;
    private String description;
}
