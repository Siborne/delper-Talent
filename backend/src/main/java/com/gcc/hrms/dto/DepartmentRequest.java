package com.gcc.hrms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DepartmentRequest(
        @NotBlank(message = "请输入部门名称") @Size(max = 64) String name,
        Long managerEmployeeId,
        @Size(max = 512) String description,
        Boolean allowManagerSalaryView
) {
}
