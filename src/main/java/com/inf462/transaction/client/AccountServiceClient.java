package com.inf462.transaction.client;

import com.inf462.transaction.dto.response.AccountDto;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountServiceClient {

    private final WebClient webClient;

    @Value("${app.account-service.url}")
    private String accountServiceUrl;

    @CircuitBreaker(name = "accountService", fallbackMethod = "checkBalanceFallback")
    public AccountDto getAccount(String accountId) {
        log.info("Calling account-service to get account details for {}", accountId);
        return webClient.get()
                .uri(accountServiceUrl + "/api/accounts/" + accountId)
                .retrieve()
                .bodyToMono(AccountDto.class)
                .block();
    }

    @CircuitBreaker(name = "accountService", fallbackMethod = "checkBalanceFallback")
    public AccountDto updateBalance(String accountId, BigDecimal amount, String type) {
        log.info("Calling account-service to update balance for account {} with amount {} and type {}", accountId, amount, type);
        return webClient.put()
                .uri(accountServiceUrl + "/api/accounts/" + accountId + "/balance")
                .bodyValue(java.util.Map.of(
                        "montant", amount,
                        "type", type
                ))
                .retrieve()
                .bodyToMono(AccountDto.class)
                .block();
    }

    public AccountDto checkBalanceFallback(String accountId, Throwable t) {
        log.error("Error calling account-service for account {}: {}", accountId, t.getMessage());
        throw new RuntimeException("Account service unavailable. Transaction cannot be processed at this time.");
    }
}
