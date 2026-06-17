package com.inf462.transaction.strategy;

import com.inf462.transaction.strategy.impl.MTNCommissionStrategy;
import com.inf462.transaction.strategy.impl.OrangeMoneyCommissionStrategy;
import com.inf462.transaction.strategy.impl.WaveCommissionStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommissionStrategyFactoryTest {

    private CommissionStrategyFactory factory;

    @BeforeEach
    void setUp() {
        factory = new CommissionStrategyFactory(List.of(
                new WaveCommissionStrategy(),
                new OrangeMoneyCommissionStrategy(),
                new MTNCommissionStrategy()
        ));
    }

    @Test
    @DisplayName("Factory retourne WaveCommissionStrategy pour WAVE")
    void shouldReturnWaveStrategy() {
        CommissionStrategy strategy = factory.getStrategy("WAVE");
        assertNotNull(strategy);
        assertEquals("WAVE", strategy.getOperatorCode());
    }

    @Test
    @DisplayName("Factory retourne OrangeMoneyCommissionStrategy pour ORANGE_MONEY")
    void shouldReturnOrangeMoneyStrategy() {
        CommissionStrategy strategy = factory.getStrategy("ORANGE_MONEY");
        assertNotNull(strategy);
        assertEquals("ORANGE_MONEY", strategy.getOperatorCode());
    }

    @Test
    @DisplayName("Factory retourne MTNCommissionStrategy pour MTN")
    void shouldReturnMTNStrategy() {
        CommissionStrategy strategy = factory.getStrategy("MTN");
        assertNotNull(strategy);
        assertEquals("MTN", strategy.getOperatorCode());
    }

    @Test
    @DisplayName("Factory est case-insensitive")
    void shouldBeCaseInsensitive() {
        assertNotNull(factory.getStrategy("wave"));
        assertNotNull(factory.getStrategy("orange_money"));
        assertNotNull(factory.getStrategy("mtn"));
    }

    @Test
    @DisplayName("Factory lance une exception pour un opérateur inconnu")
    void shouldThrowForUnknownOperator() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> factory.getStrategy("UNKNOWN")
        );
        assertTrue(ex.getMessage().contains("Opérateur inconnu"));
    }
}
