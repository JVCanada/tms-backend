package com.tms.transfer.service;

import java.math.BigDecimal;

public class FeeCalculationResult {

    private final long daysUntilTransfer;
    private final BigDecimal fixedFee;
    private final BigDecimal percentageRate;
    private final BigDecimal totalFee;

    public FeeCalculationResult(long daysUntilTransfer,
                                BigDecimal fixedFee,
                                BigDecimal percentageRate,
                                BigDecimal totalFee) {
        this.daysUntilTransfer = daysUntilTransfer;
        this.fixedFee = fixedFee;
        this.percentageRate = percentageRate;
        this.totalFee = totalFee;
    }

    public long getDaysUntilTransfer() {
        return daysUntilTransfer;
    }

    public BigDecimal getFixedFee() {
        return fixedFee;
    }

    public BigDecimal getPercentageRate() {
        return percentageRate;
    }

    public BigDecimal getTotalFee() {
        return totalFee;
    }
}
