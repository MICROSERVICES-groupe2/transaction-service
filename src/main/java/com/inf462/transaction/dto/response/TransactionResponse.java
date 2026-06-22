package com.inf462.transaction.dto.response;

import com.inf462.transaction.model.enums.TransactionStatus;
import com.inf462.transaction.model.enums.TransactionType;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
public class TransactionResponse {
    private String id;
    private String accountId;
    private String type;
    private BigDecimal montant;
    private String devise;
    private TransactionStatus statut;
    private String description;
    private BigDecimal commission;
    private Instant timestamp;
}
