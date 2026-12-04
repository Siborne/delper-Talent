package com.gcc.hrms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record SalaryRequest(
        @NotBlank(message = "请选择月份")
        @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])", message = "月份格式应为 yyyy-MM")
        String month
) {
}
