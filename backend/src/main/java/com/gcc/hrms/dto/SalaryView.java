package com.gcc.hrms.dto;

import java.math.BigDecimal;

public record SalaryView(
        Long id,
        Long employeeId,
        String empNo,
        String employeeName,
        String departmentName,
        String positionLabel,
        String month,
        BigDecimal baseSalary,
        BigDecimal positionAllowance,
        BigDecimal performancePay,
        BigDecimal grossSalary,
        BigDecimal socialInsurance,
        BigDecimal taxableIncome,
        BigDecimal tax,
        BigDecimal netSalary,
        boolean performanceMissing,
        BigDecimal adjustment,
        String adjustmentReason
) {
}
