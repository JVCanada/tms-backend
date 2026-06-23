package com.tms.transfer.dto;

import com.tms.transfer.entity.Transfer;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class TransferResponse {

    private Long id;
    private String sourceAccount;
    private String destinationAccount;
    private BigDecimal amount;
    private BigDecimal fee;
    private LocalDate transferDate;
    private LocalDate schedulingDate;
    private LocalDateTime createdAt;

    public static TransferResponse from(Transfer transfer) {
        TransferResponse response = new TransferResponse();
        response.id = transfer.getId();
        response.sourceAccount = transfer.getSourceAccount();
        response.destinationAccount = transfer.getDestinationAccount();
        response.amount = transfer.getAmount();
        response.fee = transfer.getFee();
        response.transferDate = transfer.getTransferDate();
        response.schedulingDate = transfer.getSchedulingDate();
        response.createdAt = transfer.getCreatedAt();
        return response;
    }

    public Long getId() {
        return id;
    }

    public String getSourceAccount() {
        return sourceAccount;
    }

    public String getDestinationAccount() {
        return destinationAccount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public LocalDate getTransferDate() {
        return transferDate;
    }

    public LocalDate getSchedulingDate() {
        return schedulingDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
