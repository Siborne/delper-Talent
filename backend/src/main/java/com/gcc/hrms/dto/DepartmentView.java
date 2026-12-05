package com.gcc.hrms.dto;

import java.math.BigDecimal;

public record DepartmentView(
        Long id,
        String name,
        Long managerEmployeeId,
        String managerName,
        String description,
        long employeeCount,
        BigDecimal salaryTotal,
        boolean allowManagerSalaryView
) {
}
