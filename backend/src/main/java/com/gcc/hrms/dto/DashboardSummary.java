package com.gcc.hrms.dto;

import java.math.BigDecimal;

public record DashboardSummary(
        long employeeCount,
        long activeEmployeeCount,
        long departmentCount,
        long pendingPerformanceCount,
        BigDecimal currentMonthNetSalary,
        boolean salaryVisible
) {
}
