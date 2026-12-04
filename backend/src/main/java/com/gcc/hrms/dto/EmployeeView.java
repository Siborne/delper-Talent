package com.gcc.hrms.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeView(
        Long id,
        String empNo,
        String name,
        String gender,
        LocalDate birthDate,
        String phone,
        String email,
        Long departmentId,
        String departmentName,
        String positionType,
        String positionLabel,
        LocalDate hireDate,
        String status,
        BigDecimal baseSalary,
        String avatarUrl
) {
}
