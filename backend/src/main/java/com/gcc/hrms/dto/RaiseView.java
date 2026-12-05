package com.gcc.hrms.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RaiseView(
        Long id,
        Long employeeId,
        String empNo,
        String employeeName,
        String departmentName,
        BigDecimal currentSalary,
        BigDecimal targetSalary,
        String reason,
        String status,
        String submitterName,
        LocalDateTime submittedAt,
        String managerName,
        String managerComment,
        LocalDateTime managerReviewedAt,
        String hrName,
        String hrComment,
        LocalDateTime hrReviewedAt,
        LocalDateTime revokedAt,
        LocalDateTime createdAt
) {
}
