package com.inf462.transaction.strategy;

import java.math.BigDecimal;

public interface CommissionStrategy {
    BigDecimal calculate(BigDecimal montant);
    String getOperatorCode();
    BigDecimal getRate();
}
