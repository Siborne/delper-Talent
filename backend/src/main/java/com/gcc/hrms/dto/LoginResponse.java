package com.gcc.hrms.dto;

public record LoginResponse(String token, Long userId, String displayName, String role, Long employeeId) {
}
