package com.inf462.transaction.event;

import com.inf462.transaction.model.Transaction;
import com.inf462.transaction.model.enums.TransactionStatus;
import com.inf462.transaction.model.enums.TransactionType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.math.BigDecimal;
import java.time.Instant;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionEventPublisherTest {

    @Mock
    private KafkaTemplate<String, Object> kafkaTemplate;

    @InjectMocks
    private TransactionEventPublisher publisher;

    @Test
    @DisplayName("Publication Kafka réussie sur transactions.created et audit.event")
    void shouldPublishToKafkaTopics() {
        Transaction transaction = Transaction.builder()
                .id("tx-001")
                .accountId("acc-001")
                .type(TransactionType.DEPOSIT)
                .montant(new BigDecimal("10000"))
                .devise("XAF")
                .statut(TransactionStatus.COMPLETED)
                .commission(new BigDecimal("100"))
                .commissionRate(new BigDecimal("0.01"))
                .operatorId("WAVE")
                .timestamp(Instant.now())
                .build();

        publisher.publishTransactionCreated(transaction);

        verify(kafkaTemplate).send(eq("transactions.created"), eq("tx-001"), any());
        verify(kafkaTemplate).send(eq("audit.event"), eq("tx-001"), any());
    }

    @Test
    @DisplayName("Erreur Kafka ne bloque pas — pas d'exception propagée")
    void shouldNotThrowWhenKafkaFails() {
        Transaction transaction = Transaction.builder()
                .id("tx-002")
                .accountId("acc-002")
                .type(TransactionType.WITHDRAW)
                .montant(new BigDecimal("5000"))
                .devise("XAF")
                .statut(TransactionStatus.COMPLETED)
                .commission(new BigDecimal("100"))
                .commissionRate(new BigDecimal("0.02"))
                .operatorId("ORANGE_MONEY")
                .timestamp(Instant.now())
                .build();

        when(kafkaTemplate.send(anyString(), anyString(), any()))
                .thenThrow(new RuntimeException("Kafka down"));

        // Ne doit PAS lancer d'exception
        publisher.publishTransactionCreated(transaction);
    }
}
