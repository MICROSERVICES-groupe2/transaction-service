package com.inf462.transaction.service;

import com.inf462.transaction.client.AccountServiceClient;
import com.inf462.transaction.dto.request.DepositRequest;
import com.inf462.transaction.dto.request.WithdrawRequest;
import com.inf462.transaction.dto.response.AccountDto;
import com.inf462.transaction.dto.response.TransactionResponse;
import com.inf462.transaction.event.TransactionEventPublisher;
import com.inf462.transaction.model.Transaction;
import com.inf462.transaction.model.enums.TransactionStatus;
import com.inf462.transaction.repository.TransactionRepository;
import com.inf462.transaction.repository.TransferRepository;
import com.inf462.transaction.service.impl.TransactionServiceImpl;
import com.inf462.transaction.strategy.CommissionStrategy;
import com.inf462.transaction.strategy.CommissionStrategyFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private TransferRepository transferRepository;

    @Mock
    private CommissionStrategyFactory commissionStrategyFactory;

    @Mock
    private AccountServiceClient accountServiceClient;

    @Mock
    private TransactionEventPublisher eventPublisher;

    @Mock
    private CommissionStrategy mockStrategy;

    @InjectMocks
    private TransactionServiceImpl transactionService;

    private AccountDto mockAccount;

    @BeforeEach
    void setUp() {
        mockAccount = new AccountDto();
        mockAccount.setId("acc-001");
        mockAccount.setSolde(new BigDecimal("50000"));
        mockAccount.setPlafondDepot(new BigDecimal("1000000"));
        mockAccount.setPlafondRetrait(new BigDecimal("500000"));
    }

    // --- Tests Dépôt ---

    @Test
    @DisplayName("Dépôt réussi — vérifie le statut COMPLETED et la commission")
    void deposit_ShouldReturnCompleted_WhenSuccessful() {
        DepositRequest request = new DepositRequest();
        request.setAccountId("acc-001");
        request.setMontant(new BigDecimal("10000"));
        request.setDevise("XAF");
        request.setOperatorId("WAVE");

        when(accountServiceClient.getAccount("acc-001")).thenReturn(mockAccount);
        when(commissionStrategyFactory.getStrategy("WAVE")).thenReturn(mockStrategy);
        when(mockStrategy.calculate(any())).thenReturn(new BigDecimal("100"));
        when(mockStrategy.getRate()).thenReturn(new BigDecimal("0.01"));

        Transaction saved = Transaction.builder()
                .id("tx-001")
                .statut(TransactionStatus.COMPLETED)
                .montant(new BigDecimal("10000"))
                .commission(new BigDecimal("100"))
                .build();
        when(transactionRepository.save(any(Transaction.class))).thenReturn(saved);

        TransactionResponse response = transactionService.deposit(request);

        assertNotNull(response);
        assertEquals("tx-001", response.getId());
        assertEquals(TransactionStatus.COMPLETED, response.getStatut());
        assertEquals(new BigDecimal("100"), response.getCommission());
        verify(accountServiceClient).updateBalance("acc-001", new BigDecimal("10000"), "DEPOT");
        verify(eventPublisher).publishTransactionCreated(saved);
    }

    @Test
    @DisplayName("Dépôt échoue — montant dépasse le plafond de dépôt")
    void deposit_ShouldFail_WhenAmountExceedsCeiling() {
        DepositRequest request = new DepositRequest();
        request.setAccountId("acc-001");
        request.setMontant(new BigDecimal("2000000")); // > plafondDepot
        request.setDevise("XAF");
        request.setOperatorId("WAVE");

        when(accountServiceClient.getAccount("acc-001")).thenReturn(mockAccount);

        assertThrows(IllegalArgumentException.class, () -> transactionService.deposit(request));
    }

    // --- Tests Retrait ---

    @Test
    @DisplayName("Retrait réussi — vérifie le statut COMPLETED")
    void withdraw_ShouldReturnCompleted_WhenSuccessful() {
        WithdrawRequest request = new WithdrawRequest();
        request.setAccountId("acc-001");
        request.setMontant(new BigDecimal("5000"));
        request.setDevise("XAF");
        request.setOperatorId("ORANGE_MONEY");

        when(accountServiceClient.getAccount("acc-001")).thenReturn(mockAccount);
        when(commissionStrategyFactory.getStrategy("ORANGE_MONEY")).thenReturn(mockStrategy);
        when(mockStrategy.calculate(any())).thenReturn(new BigDecimal("100"));
        when(mockStrategy.getRate()).thenReturn(new BigDecimal("0.02"));

        Transaction saved = Transaction.builder()
                .id("tx-002")
                .statut(TransactionStatus.COMPLETED)
                .montant(new BigDecimal("5000"))
                .commission(new BigDecimal("100"))
                .build();
        when(transactionRepository.save(any(Transaction.class))).thenReturn(saved);

        TransactionResponse response = transactionService.withdraw(request);

        assertNotNull(response);
        assertEquals(TransactionStatus.COMPLETED, response.getStatut());
        verify(accountServiceClient).updateBalance("acc-001", new BigDecimal("5100"), "RETRAIT");
        verify(eventPublisher).publishTransactionCreated(saved);
    }

    @Test
    @DisplayName("Retrait échoue — solde insuffisant")
    void withdraw_ShouldFail_WhenInsufficientBalance() {
        WithdrawRequest request = new WithdrawRequest();
        request.setAccountId("acc-001");
        request.setMontant(new BigDecimal("60000")); // > solde (50000)
        request.setDevise("XAF");
        request.setOperatorId("WAVE");

        when(accountServiceClient.getAccount("acc-001")).thenReturn(mockAccount);
        when(commissionStrategyFactory.getStrategy("WAVE")).thenReturn(mockStrategy);
        when(mockStrategy.calculate(any())).thenReturn(new BigDecimal("600"));
        when(mockStrategy.getRate()).thenReturn(new BigDecimal("0.01"));

        assertThrows(IllegalArgumentException.class, () -> transactionService.withdraw(request));
    }

    @Test
    @DisplayName("Retrait échoue — montant dépasse le plafond de retrait")
    void withdraw_ShouldFail_WhenAmountExceedsWithdrawCeiling() {
        WithdrawRequest request = new WithdrawRequest();
        request.setAccountId("acc-001");
        request.setMontant(new BigDecimal("600000")); // > plafondRetrait (500000)
        request.setDevise("XAF");
        request.setOperatorId("WAVE");

        // Solde suffisant mais plafond dépassé
        mockAccount.setSolde(new BigDecimal("1000000"));
        when(accountServiceClient.getAccount("acc-001")).thenReturn(mockAccount);
        when(commissionStrategyFactory.getStrategy("WAVE")).thenReturn(mockStrategy);
        when(mockStrategy.calculate(any())).thenReturn(new BigDecimal("6000"));
        when(mockStrategy.getRate()).thenReturn(new BigDecimal("0.01"));

        assertThrows(IllegalArgumentException.class, () -> transactionService.withdraw(request));
    }

    @Test
    @DisplayName("Réconciliation — met à jour le solde si les transactions indiquent un écart")
    void reconcileAccountBalance_ShouldUpdateBalance_WhenMismatchExists() {
        when(accountServiceClient.getAccount("acc-001")).thenReturn(mockAccount);
        when(transactionRepository.findByAccountId("acc-001")).thenReturn(List.of(
                Transaction.builder()
                        .type(com.inf462.transaction.model.enums.TransactionType.DEPOSIT)
                        .montant(new BigDecimal("1200"))
                        .commission(BigDecimal.ZERO)
                        .statut(com.inf462.transaction.model.enums.TransactionStatus.COMPLETED)
                        .timestamp(Instant.now())
                        .build()
        ));

        Map<String, Object> result = transactionService.reconcileAccountBalance("acc-001");

        assertEquals("acc-001", result.get("accountId"));
        assertEquals(new BigDecimal("1200"), result.get("correction"));
        verify(accountServiceClient).updateBalance("acc-001", new BigDecimal("1200"), "DEPOT");
    }
}
