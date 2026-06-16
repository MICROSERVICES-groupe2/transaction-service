package com.inf462.transaction.model;

import com.inf462.transaction.model.enums.TransferStatus;
import com.inf462.transaction.model.enums.TransferType;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;

@Document(collection = "transfers")
@Data
@Builder
public class Transfer {

    @Id
    private String id;
    
    private String sourceAccountId;
    private String destinationAccountId;
    
    private BigDecimal montant;
    private BigDecimal frais;
    
    private TransferStatus statut;
    private TransferType type;
    
    private Instant timestamp;
}
