package com.gcc.hrms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RaiseReviewRequest(
        @NotBlank(message = "请选择审批结果")
        @Pattern(regexp = "APPROVE|REJECT", message = "审批结果不正确")
        String decision,
        @Size(max = 256, message = "审批意见不能超过 256 字")
        String comment
) {
}
