package com.inf462.transaction.service;

import com.inf462.transaction.dto.request.DepositRequest;
import com.inf462.transaction.dto.request.TransferRequest;
import com.inf462.transaction.dto.request.WithdrawRequest;
import com.inf462.transaction.dto.response.TransactionResponse;
import com.inf462.transaction.dto.response.TransferResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Map;

public interface TransactionService {
    TransactionResponse deposit(DepositRequest request);
    TransactionResponse withdraw(WithdrawRequest request);
    TransferResponse transferInternal(TransferRequest request);
    TransferResponse transferExternal(TransferRequest request);
    Page<TransactionResponse> getTransactions(String accountId, Pageable pageable);
    TransactionResponse getTransactionById(String id);
    Map<String, Object> reconcileAccountBalance(String accountId);
}
