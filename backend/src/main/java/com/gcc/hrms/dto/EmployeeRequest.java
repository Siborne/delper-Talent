package com.gcc.hrms.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeRequest(
        @NotBlank(message = "请输入姓名") @Size(max = 64) String name,
        @NotBlank(message = "请选择性别") String gender,
        LocalDate birthDate,
        @Size(max = 32) String phone,
        @Email(message = "邮箱格式不正确") @Size(max = 128) String email,
        @NotNull(message = "请选择部门") Long departmentId,
        @NotBlank(message = "请选择岗位") String positionType,
        @NotNull(message = "请选择入职日期") LocalDate hireDate,
        @NotNull(message = "请输入基本工资")
        @DecimalMin(value = "0", message = "基本工资不能为负数") BigDecimal baseSalary,
        String avatarUrl
) {
}
