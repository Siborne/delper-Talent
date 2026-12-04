package com.gcc.hrms.salary;

import java.math.BigDecimal;

public class TesterSalaryCalculator implements SalaryCalculator {

    @Override
    public BigDecimal allowance() {
        return new BigDecimal("1000.00");
    }

    @Override
    public BigDecimal performancePay(BigDecimal baseSalary, BigDecimal performanceFactor) {
        return baseSalary.multiply(performanceFactor).multiply(new BigDecimal("0.15"));
    }
}
