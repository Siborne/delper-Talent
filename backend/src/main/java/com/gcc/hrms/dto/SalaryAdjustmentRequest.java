package com.gcc.hrms.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record SalaryAdjustmentRequest(
        @NotNull(message = "请输入调整金额")
        @DecimalMin(value = "-100000", message = "调整金额不能小于 -100000")
        @DecimalMax(value = "100000", message = "调整金额不能大于 100000")
        BigDecimal adjustment,
        @Size(max = 256, message = "调整说明不能超过 256 字")
        String reason
) {
}
