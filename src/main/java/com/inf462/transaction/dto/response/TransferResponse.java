package com.inf462.transaction.dto.response;

import com.inf462.transaction.model.enums.TransferStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
public class TransferResponse {
    private String id;
    private TransferStatus statut;
    private BigDecimal montant;
    private BigDecimal frais;
    private Instant timestamp;
}
