package com.inf462.transaction.service.impl;

import com.inf462.transaction.client.AccountServiceClient;
import com.inf462.transaction.dto.request.DepositRequest;
import com.inf462.transaction.dto.request.TransferRequest;
import com.inf462.transaction.dto.request.WithdrawRequest;
import com.inf462.transaction.dto.response.AccountDto;
import com.inf462.transaction.dto.response.TransactionResponse;
import com.inf462.transaction.dto.response.TransferResponse;
import com.inf462.transaction.event.TransactionEventPublisher;
import com.inf462.transaction.model.Transaction;
import com.inf462.transaction.model.Transfer;
import com.inf462.transaction.model.enums.TransactionStatus;
import com.inf462.transaction.model.enums.TransactionType;
import com.inf462.transaction.model.enums.TransferStatus;
import com.inf462.transaction.model.enums.TransferType;
import com.inf462.transaction.repository.TransactionRepository;
import com.inf462.transaction.repository.TransferRepository;
import com.inf462.transaction.service.TransactionService;
import com.inf462.transaction.strategy.CommissionStrategyFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final TransferRepository transferRepository;
    private final CommissionStrategyFactory commissionStrategyFactory;
    private final AccountServiceClient accountServiceClient;
    private final TransactionEventPublisher eventPublisher;

    @Override
    public TransactionResponse deposit(DepositRequest request) {
        AccountDto account = accountServiceClient.getAccount(request.getAccountId());
        
        if (request.getMontant().compareTo(account.getPlafondDepot()) > 0) {
            throw new IllegalArgumentException("Montant dépasse le plafond de dépôt");
        }

        BigDecimal commission = commissionStrategyFactory.getStrategy(request.getOperatorId()).calculate(request.getMontant());
        BigDecimal rate = commissionStrategyFactory.getStrategy(request.getOperatorId()).getRate();

        Transaction transaction = Transaction.builder()
                .accountId(request.getAccountId())
                .type(TransactionType.DEPOSIT)
                .montant(request.getMontant())
                .devise(request.getDevise())
                .statut(TransactionStatus.COMPLETED)
                .commission(commission)
                .commissionRate(rate)
                .operatorId(request.getOperatorId())
                .description(request.getDescription())
                .timestamp(Instant.now())
                .build();

        Transaction saved = transactionRepository.save(transaction);
        eventPublisher.publishTransactionCreated(saved);

        return mapToResponse(saved);
    }

    @Override
    public TransactionResponse withdraw(WithdrawRequest request) {
        AccountDto account = accountServiceClient.getAccount(request.getAccountId());
        
        BigDecimal commission = commissionStrategyFactory.getStrategy(request.getOperatorId()).calculate(request.getMontant());
        BigDecimal rate = commissionStrategyFactory.getStrategy(request.getOperatorId()).getRate();
        
        BigDecimal totalDeduction = request.getMontant().add(commission);

        if (totalDeduction.compareTo(account.getSolde()) > 0) {
            throw new IllegalArgumentException("Solde insuffisant pour ce retrait et les commissions");
        }
        
        if (request.getMontant().compareTo(account.getPlafondRetrait()) > 0) {
            throw new IllegalArgumentException("Montant dépasse le plafond de retrait");
        }

        Transaction transaction = Transaction.builder()
                .accountId(request.getAccountId())
                .type(TransactionType.WITHDRAW)
                .montant(request.getMontant())
                .devise(request.getDevise())
                .statut(TransactionStatus.COMPLETED)
                .commission(commission)
                .commissionRate(rate)
                .operatorId(request.getOperatorId())
                .description(request.getDescription())
                .timestamp(Instant.now())
                .build();

        Transaction saved = transactionRepository.save(transaction);
        eventPublisher.publishTransactionCreated(saved);

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public TransferResponse transferInternal(TransferRequest request) {
        return processTransfer(request, TransferType.INTERNAL);
    }

    @Override
    @Transactional
    public TransferResponse transferExternal(TransferRequest request) {
        return processTransfer(request, TransferType.EXTERNAL);
    }
    
    private TransferResponse processTransfer(TransferRequest request, TransferType type) {
        AccountDto sourceAccount = accountServiceClient.getAccount(request.getSourceAccountId());
        // Verify destination exists too
        accountServiceClient.getAccount(request.getDestinationAccountId());

        BigDecimal frais = commissionStrategyFactory.getStrategy(request.getOperatorId()).calculate(request.getMontant());
        BigDecimal rate = commissionStrategyFactory.getStrategy(request.getOperatorId()).getRate();
        BigDecimal totalDeduction = request.getMontant().add(frais);

        if (totalDeduction.compareTo(sourceAccount.getSolde()) > 0) {
            throw new IllegalArgumentException("Solde insuffisant pour le transfert");
        }

        Transfer transfer = Transfer.builder()
                .sourceAccountId(request.getSourceAccountId())
                .destinationAccountId(request.getDestinationAccountId())
                .montant(request.getMontant())
                .frais(frais)
                .type(type)
                .statut(TransferStatus.COMPLETED)
                .timestamp(Instant.now())
                .build();

        Transfer savedTransfer = transferRepository.save(transfer);

        Transaction outTransaction = Transaction.builder()
                .accountId(request.getSourceAccountId())
                .type(TransactionType.TRANSFER_OUT)
                .montant(request.getMontant())
                .devise("XAF")
                .statut(TransactionStatus.COMPLETED)
                .commission(frais)
                .commissionRate(rate)
                .operatorId(request.getOperatorId())
                .description(request.getDescription() != null ? request.getDescription() : "Transfer to " + request.getDestinationAccountId())
                .timestamp(Instant.now())
                .build();
        
        Transaction inTransaction = Transaction.builder()
                .accountId(request.getDestinationAccountId())
                .type(TransactionType.TRANSFER_IN)
                .montant(request.getMontant())
                .devise("XAF")
                .statut(TransactionStatus.COMPLETED)
                .commission(BigDecimal.ZERO)
                .commissionRate(BigDecimal.ZERO)
                .operatorId(request.getOperatorId())
                .description("Transfer from " + request.getSourceAccountId())
                .timestamp(Instant.now())
                .build();

        Transaction savedOut = transactionRepository.save(outTransaction);
        Transaction savedIn = transactionRepository.save(inTransaction);

        eventPublisher.publishTransactionCreated(savedOut);
        eventPublisher.publishTransactionCreated(savedIn);

        return TransferResponse.builder()
                .id(savedTransfer.getId())
                .statut(savedTransfer.getStatut())
                .montant(savedTransfer.getMontant())
                .frais(savedTransfer.getFrais())
                .timestamp(savedTransfer.getTimestamp())
                .build();
    }

    @Override
    public Page<TransactionResponse> getTransactions(String accountId, Pageable pageable) {
        return transactionRepository.findByAccountId(accountId, pageable).map(this::mapToResponse);
    }

    @Override
    public TransactionResponse getTransactionById(String id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transaction non trouvée"));
        return mapToResponse(transaction);
    }

    private TransactionResponse mapToResponse(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId())
                .statut(t.getStatut())
                .montant(t.getMontant())
                .commission(t.getCommission())
                .timestamp(t.getTimestamp())
                .build();
    }
}
