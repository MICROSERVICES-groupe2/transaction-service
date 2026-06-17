package com.inf462.transaction.event;

import com.inf462.transaction.model.Transaction;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Publie les événements de transaction sur Kafka.
 * - Topic "transactions.created" : pour la consommation downstream
 * - Topic "audit.event" : pour la traçabilité (audit-service)
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TransactionEventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void publishTransactionCreated(Transaction transaction) {
        Map<String, Object> event = buildEvent("TRANSACTION_CREATED", transaction);

        // Publication sur le topic principal
        try {
            kafkaTemplate.send("transactions.created", transaction.getId(), event);
            log.info("Événement TRANSACTION_CREATED publié pour la transaction : {}", transaction.getId());
        } catch (Exception e) {
            log.error("Échec de publication Kafka (transactions.created) pour {} : {}", transaction.getId(), e.getMessage());
            // On ne bloque pas la transaction si Kafka échoue
        }

        // Publication sur le topic d'audit
        try {
            kafkaTemplate.send("audit.event", transaction.getId(), event);
            log.info("Événement d'audit publié pour la transaction : {}", transaction.getId());
        } catch (Exception e) {
            log.error("Échec de publication Kafka (audit.event) pour {} : {}", transaction.getId(), e.getMessage());
        }
    }

    private Map<String, Object> buildEvent(String eventType, Transaction transaction) {
        Map<String, Object> event = new HashMap<>();
        event.put("eventId", UUID.randomUUID().toString());
        event.put("eventType", eventType);
        event.put("timestamp", Instant.now().toString());

        Map<String, Object> payload = new HashMap<>();
        payload.put("id", transaction.getId());
        payload.put("accountId", transaction.getAccountId());
        payload.put("type", transaction.getType().name());
        payload.put("montant", transaction.getMontant());
        payload.put("devise", transaction.getDevise());
        payload.put("statut", transaction.getStatut().name());
        payload.put("commission", transaction.getCommission());
        payload.put("commissionRate", transaction.getCommissionRate());
        payload.put("operatorId", transaction.getOperatorId());
        payload.put("timestamp", transaction.getTimestamp().toString());
        event.put("payload", payload);

        return event;
    }
}
