package com.gcc.hrms.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("performance")
public class Performance {

    @TableId(type = IdType.AUTO)
    private Long id;
    private Long employeeId;
    private String month;
    private BigDecimal score;
    private String grade;
    private Long reviewerUserId;
    private String comment;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
