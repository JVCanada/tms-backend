package com.tms.transfer.controller;

import com.tms.transfer.dto.CreateTransferRequest;
import com.tms.transfer.dto.ErrorResponse;
import com.tms.transfer.dto.FeePreviewResponse;
import com.tms.transfer.dto.TransferResponse;
import com.tms.transfer.exception.InvalidTransferException;
import com.tms.transfer.exception.NoApplicableFeeException;
import com.tms.transfer.service.TransferService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/transfers")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    public ResponseEntity<TransferResponse> scheduleTransfer(
            @Valid @RequestBody CreateTransferRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transferService.scheduleTransfer(request));
    }

    @GetMapping
    public ResponseEntity<List<TransferResponse>> listTransfers() {
        return ResponseEntity.ok(transferService.findAll());
    }

    @GetMapping("/fee-preview")
    public ResponseEntity<FeePreviewResponse> previewFee(
            @RequestParam BigDecimal amount,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate transferDate) {
        return ResponseEntity.ok(transferService.previewFee(amount, transferDate));
    }

    @ExceptionHandler(NoApplicableFeeException.class)
    public ResponseEntity<ErrorResponse> handleNoApplicableFee(NoApplicableFeeException ex) {
        return ResponseEntity.badRequest().body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(InvalidTransferException.class)
    public ResponseEntity<ErrorResponse> handleInvalidTransfer(InvalidTransferException ex) {
        return ResponseEntity.badRequest().body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return ResponseEntity.badRequest().body(new ErrorResponse(message));
    }
}
