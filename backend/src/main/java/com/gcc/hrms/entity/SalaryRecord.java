package com.gcc.hrms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("salary_record")
public class SalaryRecord {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long employeeId;
    private String month;
    private BigDecimal baseSalary;
    private BigDecimal positionAllowance;
    private BigDecimal performancePay;
    private BigDecimal grossSalary;
    private BigDecimal socialInsurance;
    private BigDecimal taxableIncome;
    private BigDecimal tax;
    private BigDecimal netSalary;
    private Boolean performanceMissing;
    private BigDecimal adjustment;
    private String adjustmentReason;
    private LocalDateTime createdAt;
}
