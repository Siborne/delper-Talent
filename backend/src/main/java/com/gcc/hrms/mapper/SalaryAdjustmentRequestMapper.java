package com.gcc.hrms.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.gcc.hrms.entity.SalaryAdjustmentRequest;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

public interface SalaryAdjustmentRequestMapper extends BaseMapper<SalaryAdjustmentRequest> {

    @Update("""
            UPDATE salary_adjustment_request
            SET status = #{status},
                hr_user_id = #{hrUserId},
                hr_comment = #{hrComment},
                hr_reviewed_at = #{hrReviewedAt},
                manager_user_id = NULL,
                manager_comment = NULL,
                manager_reviewed_at = NULL
            WHERE id = #{id}
            """)
    int sendBackToManager(@Param("id") Long id,
                          @Param("status") String status,
                          @Param("hrUserId") Long hrUserId,
                          @Param("hrComment") String hrComment,
                          @Param("hrReviewedAt") LocalDateTime hrReviewedAt);
}
