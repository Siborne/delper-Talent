package com.gcc.hrms.salary;

import com.gcc.hrms.common.BusinessException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PerformanceGradeTest {

    @Test
    void rejectsScoresOutsideRange() {
        assertThatThrownBy(() -> PerformanceGrade.fromScore(new BigDecimal("-1")))
                .isInstanceOf(BusinessException.class);
        assertThatThrownBy(() -> PerformanceGrade.fromScore(new BigDecimal("101")))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void mapsEveryGradeToExpectedFactor() {
        assertThat(PerformanceGrade.S.getFactor()).isEqualByComparingTo("1.20");
        assertThat(PerformanceGrade.A.getFactor()).isEqualByComparingTo("1.10");
        assertThat(PerformanceGrade.B.getFactor()).isEqualByComparingTo("1.00");
        assertThat(PerformanceGrade.C.getFactor()).isEqualByComparingTo("0.80");
        assertThat(PerformanceGrade.D.getFactor()).isEqualByComparingTo("0.60");
    }
}
