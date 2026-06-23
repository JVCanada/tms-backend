package com.tms.transfer.service;

import com.tms.transfer.dto.CreateTransferRequest;
import com.tms.transfer.dto.FeePreviewResponse;
import com.tms.transfer.dto.TransferResponse;
import com.tms.transfer.entity.Transfer;
import com.tms.transfer.exception.InvalidTransferException;
import com.tms.transfer.repository.TransferRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransferService {

    private final TransferRepository transferRepository;
    private final FeeCalculationService feeCalculationService;

    public TransferService(TransferRepository transferRepository,
                           FeeCalculationService feeCalculationService) {
        this.transferRepository = transferRepository;
        this.feeCalculationService = feeCalculationService;
    }

    @Transactional
    public TransferResponse scheduleTransfer(CreateTransferRequest request) {
        validateAccounts(request);

        LocalDate schedulingDate = LocalDate.now();
        FeeCalculationResult feeResult = feeCalculationService.calculate(
                request.getAmount(),
                schedulingDate,
                request.getTransferDate());

        Transfer transfer = new Transfer(
                request.getSourceAccount(),
                request.getDestinationAccount(),
                request.getAmount(),
                feeResult.getTotalFee(),
                request.getTransferDate(),
                schedulingDate);

        return TransferResponse.from(transferRepository.save(transfer));
    }

    @Transactional(readOnly = true)
    public List<TransferResponse> findAll() {
        return transferRepository.findAll().stream()
                .map(TransferResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public FeePreviewResponse previewFee(BigDecimal amount, LocalDate transferDate) {
        LocalDate schedulingDate = LocalDate.now();
        FeeCalculationResult feeResult = feeCalculationService.calculate(amount, schedulingDate, transferDate);

        return new FeePreviewResponse(
                schedulingDate,
                transferDate,
                feeResult.getDaysUntilTransfer(),
                feeResult.getFixedFee(),
                feeResult.getPercentageRate(),
                amount,
                feeResult.getTotalFee());
    }

    private void validateAccounts(CreateTransferRequest request) {
        if (request.getSourceAccount().equals(request.getDestinationAccount())) {
            throw new InvalidTransferException(
                    "Conta de origem e conta de destino não podem ser iguais");
        }
    }
}
