package com.inf462.transaction.controller;

import com.inf462.transaction.dto.request.DepositRequest;
import com.inf462.transaction.dto.request.TransferRequest;
import com.inf462.transaction.dto.request.WithdrawRequest;
import com.inf462.transaction.dto.response.TransactionResponse;
import com.inf462.transaction.dto.response.TransferResponse;
import com.inf462.transaction.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(@Valid @RequestBody DepositRequest request) {
        return new ResponseEntity<>(transactionService.deposit(request), HttpStatus.CREATED);
    }

    @PostMapping("/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(@Valid @RequestBody WithdrawRequest request) {
        return new ResponseEntity<>(transactionService.withdraw(request), HttpStatus.CREATED);
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransferResponse> transfer(@Valid @RequestBody TransferRequest request) {
        return new ResponseEntity<>(transactionService.transferInternal(request), HttpStatus.CREATED);
    }

    @PostMapping("/transfers/internal")
    public ResponseEntity<TransferResponse> transferInternal(@Valid @RequestBody TransferRequest request) {
        return new ResponseEntity<>(transactionService.transferInternal(request), HttpStatus.CREATED);
    }

    @PostMapping("/transfers/external")
    public ResponseEntity<TransferResponse> transferExternal(@Valid @RequestBody TransferRequest request) {
        return new ResponseEntity<>(transactionService.transferExternal(request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<Page<TransactionResponse>> getTransactions(
            @RequestParam String accountId, Pageable pageable) {
        return ResponseEntity.ok(transactionService.getTransactions(accountId, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionResponse> getTransactionById(@PathVariable String id) {
        return ResponseEntity.ok(transactionService.getTransactionById(id));
    }

    @PostMapping("/reconcile/{accountId}")
    public ResponseEntity<Map<String, Object>> reconcileAccountBalance(@PathVariable String accountId) {
        return ResponseEntity.ok(transactionService.reconcileAccountBalance(accountId));
    }
}
