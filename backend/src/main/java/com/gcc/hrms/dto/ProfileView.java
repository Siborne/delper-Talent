package com.gcc.hrms.dto;

public record ProfileView(
        Long userId,
        String username,
        String displayName,
        String role,
        EmployeeView employee
) {
}
