package com.tms.transfer.service;

import com.tms.transfer.exception.NoApplicableFeeException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FeeCalculationServiceTest {

    private final FeeCalculationService feeCalculationService = new FeeCalculationService();

    @Test
    void shouldCalculateFeeForSameDayTransfer() {
        LocalDate today = LocalDate.of(2026, 6, 22);
        FeeCalculationResult result = feeCalculationService.calculate(
                new BigDecimal("1000.00"), today, today);

        assertEquals(0, result.getDaysUntilTransfer());
        assertEquals(new BigDecimal("3.00"), result.getFixedFee());
        assertEquals(new BigDecimal("2.5"), result.getPercentageRate());
        assertEquals(new BigDecimal("28.00"), result.getTotalFee());
    }

    @Test
    void shouldCalculateFeeForTransferWithinTenDays() {
        LocalDate schedulingDate = LocalDate.of(2026, 6, 22);
        LocalDate transferDate = LocalDate.of(2026, 6, 25);

        FeeCalculationResult result = feeCalculationService.calculate(
                new BigDecimal("500.00"), schedulingDate, transferDate);

        assertEquals(3, result.getDaysUntilTransfer());
        assertEquals(new BigDecimal("12.00"), result.getFixedFee());
        assertEquals(BigDecimal.ZERO, result.getPercentageRate());
        assertEquals(new BigDecimal("12.00"), result.getTotalFee());
    }

    @Test
    void shouldCalculateFeeForTransferBetweenElevenAndTwentyDays() {
        LocalDate schedulingDate = LocalDate.of(2026, 6, 22);
        LocalDate transferDate = LocalDate.of(2026, 7, 5);

        FeeCalculationResult result = feeCalculationService.calculate(
                new BigDecimal("1000.00"), schedulingDate, transferDate);

        assertEquals(13, result.getDaysUntilTransfer());
        assertEquals(BigDecimal.ZERO, result.getFixedFee());
        assertEquals(new BigDecimal("8.2"), result.getPercentageRate());
        assertEquals(new BigDecimal("82.00"), result.getTotalFee());
    }

    @Test
    void shouldCalculateFeeForTransferBetweenFortyOneAndFiftyDays() {
        LocalDate schedulingDate = LocalDate.of(2026, 6, 22);
        LocalDate transferDate = LocalDate.of(2026, 8, 6);

        FeeCalculationResult result = feeCalculationService.calculate(
                new BigDecimal("2000.00"), schedulingDate, transferDate);

        assertEquals(45, result.getDaysUntilTransfer());
        assertEquals(new BigDecimal("1.7"), result.getPercentageRate());
        assertEquals(new BigDecimal("34.00"), result.getTotalFee());
    }

    @Test
    void shouldRejectTransferBeyondFiftyDays() {
        LocalDate schedulingDate = LocalDate.of(2026, 6, 22);
        LocalDate transferDate = LocalDate.of(2026, 8, 15);

        assertThrows(NoApplicableFeeException.class, () ->
                feeCalculationService.calculate(new BigDecimal("100.00"), schedulingDate, transferDate));
    }
}
