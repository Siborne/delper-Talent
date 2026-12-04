package com.gcc.hrms.salary;

import com.gcc.hrms.entity.PositionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class PositionTypeTest {

    @Test
    void eachPositionHasItsOwnAllowance() {
        assertThat(PositionType.DEVELOPER.allowance()).isEqualByComparingTo("1500.00");
        assertThat(PositionType.TESTER.allowance()).isEqualByComparingTo("1000.00");
        assertThat(PositionType.PRODUCT_MANAGER.allowance()).isEqualByComparingTo("2000.00");
        assertThat(PositionType.ADMIN_STAFF.allowance()).isEqualByComparingTo("500.00");
    }

    @Test
    void performancePayUsesPositionSpecificRate() {
        BigDecimal base = new BigDecimal("10000.00");
        BigDecimal factor = new BigDecimal("1.00");

        assertThat(PositionType.DEVELOPER.createCalculator().performancePay(base, factor))
                .isEqualByComparingTo("2000.00");
        assertThat(PositionType.TESTER.createCalculator().performancePay(base, factor))
                .isEqualByComparingTo("1500.00");
        assertThat(PositionType.PRODUCT_MANAGER.createCalculator().performancePay(base, factor))
                .isEqualByComparingTo("2500.00");
        assertThat(PositionType.ADMIN_STAFF.createCalculator().performancePay(base, factor))
                .isEqualByComparingTo("1000.00");
    }
}
