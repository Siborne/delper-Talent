package com.gcc.hrms.salary;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Component
public class TaxCalculator {

    private static final BigDecimal THRESHOLD = new BigDecimal("5000.00");

    public BigDecimal taxableIncome(BigDecimal grossSalary, BigDecimal socialInsurance) {
        BigDecimal taxable = grossSalary.subtract(THRESHOLD).subtract(socialInsurance);
        return taxable.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal tax(BigDecimal taxableIncome) {
        BigDecimal tax;
        if (taxableIncome.compareTo(new BigDecimal("3000")) <= 0) {
            tax = taxableIncome.multiply(new BigDecimal("0.03"));
        } else if (taxableIncome.compareTo(new BigDecimal("12000")) <= 0) {
            tax = taxableIncome.multiply(new BigDecimal("0.10")).subtract(new BigDecimal("210"));
        } else if (taxableIncome.compareTo(new BigDecimal("25000")) <= 0) {
            tax = taxableIncome.multiply(new BigDecimal("0.20")).subtract(new BigDecimal("1410"));
        } else if (taxableIncome.compareTo(new BigDecimal("35000")) <= 0) {
            tax = taxableIncome.multiply(new BigDecimal("0.25")).subtract(new BigDecimal("2660"));
        } else {
            tax = taxableIncome.multiply(new BigDecimal("0.30")).subtract(new BigDecimal("4410"));
        }
        return tax.max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }
}
