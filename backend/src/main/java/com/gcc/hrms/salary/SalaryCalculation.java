package com.gcc.hrms.salary;

import java.math.BigDecimal;

public record SalaryCalculation(
        BigDecimal baseSalary,
        BigDecimal positionAllowance,
        BigDecimal performancePay,
        BigDecimal grossSalary,
        BigDecimal socialInsurance,
        BigDecimal taxableIncome,
        BigDecimal tax,
        BigDecimal netSalary,
        boolean performanceMissing
) {
}
