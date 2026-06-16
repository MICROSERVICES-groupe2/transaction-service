package com.inf462.transaction.strategy;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class CommissionStrategyFactory {

    private final List<CommissionStrategy> strategies;

    /**
     * Retourne la stratégie de commission correspondant à l'opérateur.
     * @param operatorCode code opérateur (WAVE, ORANGE_MONEY, MTN)
     * @return la stratégie correspondante
     * @throws IllegalArgumentException si l'opérateur est inconnu
     */
    public CommissionStrategy getStrategy(String operatorCode) {
        return strategies.stream()
                .filter(s -> s.getOperatorCode().equalsIgnoreCase(operatorCode))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Opérateur inconnu : " + operatorCode + ". Opérateurs supportés : WAVE, ORANGE_MONEY, MTN"));
    }
}
