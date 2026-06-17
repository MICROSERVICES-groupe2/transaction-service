package com.inf462.transaction.model;

import com.inf462.transaction.model.enums.TransactionStatus;
import com.inf462.transaction.model.enums.TransactionType;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;

@Document(collection = "transactions")
@CompoundIndexes({
    @CompoundIndex(name = "account_timestamp_idx", def = "{'accountId': 1, 'timestamp': -1}")
})
@Data
@Builder
public class Transaction {

    @Id
    private String id;
    
    @Indexed
    private String accountId;
    
    private TransactionType type;
    private BigDecimal montant;
    private String devise;
    
    @Indexed
    private TransactionStatus statut;
    
    private BigDecimal commission;
    private BigDecimal commissionRate;
    private String operatorId;
    private String description;
    
    private Map<String, Object> metadata;
    
    @Indexed
    private Instant timestamp;
}
