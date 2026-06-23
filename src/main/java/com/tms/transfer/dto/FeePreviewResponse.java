package com.tms.transfer.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class FeePreviewResponse {

    private LocalDate schedulingDate;
    private LocalDate transferDate;
    private long daysUntilTransfer;
    private BigDecimal fixedFee;
    private BigDecimal percentageRate;
    private BigDecimal amount;
    private BigDecimal totalFee;

    public FeePreviewResponse(LocalDate schedulingDate,
                              LocalDate transferDate,
                              long daysUntilTransfer,
                              BigDecimal fixedFee,
                              BigDecimal percentageRate,
                              BigDecimal amount,
                              BigDecimal totalFee) {
        this.schedulingDate = schedulingDate;
        this.transferDate = transferDate;
        this.daysUntilTransfer = daysUntilTransfer;
        this.fixedFee = fixedFee;
        this.percentageRate = percentageRate;
        this.amount = amount;
        this.totalFee = totalFee;
    }

    public LocalDate getSchedulingDate() {
        return schedulingDate;
    }

    public LocalDate getTransferDate() {
        return transferDate;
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

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getTotalFee() {
        return totalFee;
    }
}
