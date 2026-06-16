package com.inf462.transaction.strategy.impl;

import com.inf462.transaction.strategy.CommissionStrategy;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class WaveCommissionStrategy implements CommissionStrategy {

    private static final BigDecimal RATE = new BigDecimal("0.01"); // 1%

    @Override
    public BigDecimal calculate(BigDecimal montant) {
        return montant.multiply(RATE).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getOperatorCode() {
        return "WAVE";
    }

    @Override
    public BigDecimal getRate() {
        return RATE;
    }
}
