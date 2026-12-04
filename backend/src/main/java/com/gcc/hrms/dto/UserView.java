package com.gcc.hrms.dto;

public record UserView(
        Long id,
        String username,
        String displayName,
        String role,
        Long employeeId,
        String employeeName,
        String status
) {
}
