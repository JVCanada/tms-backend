package com.tms.transfer.service;

import com.tms.transfer.exception.InvalidTransferException;
import com.tms.transfer.exception.NoApplicableFeeException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class FeeCalculationService {

    public FeeCalculationResult calculate(BigDecimal amount, LocalDate schedulingDate, LocalDate transferDate) {
        if (transferDate.isBefore(schedulingDate)) {
            throw new InvalidTransferException(
                    "A data da transferência não pode ser anterior à data de agendamento");
        }

        long days = ChronoUnit.DAYS.between(schedulingDate, transferDate);
        BigDecimal fixedFee;
        BigDecimal percentageRate;

        if (days == 0) {
            fixedFee = new BigDecimal("3.00");
            percentageRate = new BigDecimal("2.5");
        } else if (days <= 10) {
            fixedFee = new BigDecimal("12.00");
            percentageRate = BigDecimal.ZERO;
        } else if (days <= 20) {
            fixedFee = BigDecimal.ZERO;
            percentageRate = new BigDecimal("8.2");
        } else if (days <= 30) {
            fixedFee = BigDecimal.ZERO;
            percentageRate = new BigDecimal("6.9");
        } else if (days <= 40) {
            fixedFee = BigDecimal.ZERO;
            percentageRate = new BigDecimal("4.7");
        } else if (days <= 50) {
            fixedFee = BigDecimal.ZERO;
            percentageRate = new BigDecimal("1.7");
        } else {
            throw new NoApplicableFeeException(
                    "Não há taxa aplicável para transferências com prazo superior a 50 dias");
        }

        BigDecimal percentageFee = amount
                .multiply(percentageRate)
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        BigDecimal totalFee = fixedFee.add(percentageFee).setScale(2, RoundingMode.HALF_UP);

        return new FeeCalculationResult(days, fixedFee, percentageRate, totalFee);
    }
}
