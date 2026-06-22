package com.inf462.transaction.repository;

import com.inf462.transaction.model.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface TransactionRepository extends MongoRepository<Transaction, String> {
    Page<Transaction> findByAccountId(String accountId, Pageable pageable);
    List<Transaction> findByAccountId(String accountId);
}
