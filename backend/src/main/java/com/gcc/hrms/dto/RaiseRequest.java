package com.gcc.hrms.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record RaiseRequest(
        @NotNull(message = "请输入期望基本工资")
        @DecimalMin(value = "0", message = "期望基本工资不能为负数")
        @DecimalMax(value = "1000000", message = "期望基本工资过大")
        BigDecimal targetSalary,
        @NotBlank(message = "请填写申请理由")
        @Size(max = 512, message = "申请理由不能超过 512 字")
        String reason
) {
}
