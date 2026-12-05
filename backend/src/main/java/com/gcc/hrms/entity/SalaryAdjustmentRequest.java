package com.gcc.hrms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("salary_adjustment_request")
public class SalaryAdjustmentRequest {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long employeeId;
    private BigDecimal currentSalary;
    private BigDecimal targetSalary;
    private String reason;
    private String status;
    private Long submitterUserId;
    private Long managerUserId;
    private String managerComment;
    private LocalDateTime managerReviewedAt;
    private Long hrUserId;
    private String hrComment;
    private LocalDateTime hrReviewedAt;
    private LocalDateTime revokedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
