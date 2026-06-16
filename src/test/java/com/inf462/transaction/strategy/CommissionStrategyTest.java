package com.inf462.transaction.strategy;

import com.inf462.transaction.strategy.impl.MTNCommissionStrategy;
import com.inf462.transaction.strategy.impl.OrangeMoneyCommissionStrategy;
import com.inf462.transaction.strategy.impl.WaveCommissionStrategy;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CommissionStrategyTest {

    private final WaveCommissionStrategy wave = new WaveCommissionStrategy();
    private final OrangeMoneyCommissionStrategy orange = new OrangeMoneyCommissionStrategy();
    private final MTNCommissionStrategy mtn = new MTNCommissionStrategy();

    @Test
    @DisplayName("Wave — commission 1% sur 10 000")
    void wave_ShouldCalculate1Percent() {
        BigDecimal result = wave.calculate(new BigDecimal("10000"));
        assertEquals(new BigDecimal("100.00"), result);
        assertEquals("WAVE", wave.getOperatorCode());
        assertEquals(new BigDecimal("0.01"), wave.getRate());
    }

    @Test
    @DisplayName("Orange Money — commission 2% sur 10 000")
    void orangeMoney_ShouldCalculate2Percent() {
        BigDecimal result = orange.calculate(new BigDecimal("10000"));
        assertEquals(new BigDecimal("200.00"), result);
        assertEquals("ORANGE_MONEY", orange.getOperatorCode());
        assertEquals(new BigDecimal("0.02"), orange.getRate());
    }

    @Test
    @DisplayName("MTN — commission 1.5% sur 10 000")
    void mtn_ShouldCalculate1Point5Percent() {
        BigDecimal result = mtn.calculate(new BigDecimal("10000"));
        assertEquals(new BigDecimal("150.00"), result);
        assertEquals("MTN", mtn.getOperatorCode());
        assertEquals(new BigDecimal("0.015"), mtn.getRate());
    }

    @Test
    @DisplayName("Commission sur montant zéro retourne zéro")
    void anyStrategy_ShouldReturnZero_WhenAmountIsZero() {
        assertEquals(new BigDecimal("0.00"), wave.calculate(BigDecimal.ZERO));
        assertEquals(new BigDecimal("0.00"), orange.calculate(BigDecimal.ZERO));
        assertEquals(new BigDecimal("0.00"), mtn.calculate(BigDecimal.ZERO));
    }
}
