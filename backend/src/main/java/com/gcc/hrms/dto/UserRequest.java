package com.gcc.hrms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequest(
        @NotBlank(message = "请输入账号") @Size(max = 64) String username,
        @Size(min = 8, max = 64, message = "密码长度应为 8 到 64 位") String password,
        @NotBlank(message = "请输入显示名") @Size(max = 64) String displayName,
        @NotBlank(message = "请选择角色") String role,
        Long employeeId
) {
}
