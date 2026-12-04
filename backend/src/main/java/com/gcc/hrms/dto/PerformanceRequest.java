package com.gcc.hrms.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record PerformanceRequest(
        @NotNull(message = "请选择员工") Long employeeId,
        @NotBlank(message = "请选择月份")
        @Pattern(regexp = "\\d{4}-(0[1-9]|1[0-2])", message = "月份格式应为 yyyy-MM")
        String month,
        @NotNull(message = "请输入绩效分")
        @DecimalMin(value = "0", message = "绩效分不能小于 0")
        @DecimalMax(value = "100", message = "绩效分不能大于 100")
        BigDecimal score,
        @Size(max = 512) String comment
) {
}
