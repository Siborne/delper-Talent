package com.gcc.hrms.dto;

import java.math.BigDecimal;
import java.util.List;

public record SalarySummary(
        String month,
        long employeeCount,
        BigDecimal totalGross,
        BigDecimal totalNet,
        BigDecimal totalTax,
        List<DepartmentSalary> departments
) {

    public record DepartmentSalary(Long departmentId, String departmentName, long employeeCount, BigDecimal totalNet) {
    }
}
