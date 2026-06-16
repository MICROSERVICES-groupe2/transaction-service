package com.inf462.transaction.dto.response;

import com.inf462.transaction.model.enums.TransactionStatus;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
public class TransactionResponse {
    private String id;
    private TransactionStatus statut;
    private BigDecimal montant;
    private BigDecimal commission;
    private Instant timestamp;
}
