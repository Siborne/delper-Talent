package com.gcc.hrms.dto;

import java.math.BigDecimal;

public record PerformanceView(
        Long id,
        Long employeeId,
        String empNo,
        String employeeName,
        String departmentName,
        String month,
        BigDecimal score,
        String grade,
        String reviewerName,
        String comment
) {
}
