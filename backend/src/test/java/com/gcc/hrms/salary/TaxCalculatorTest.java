package com.gcc.hrms.salary;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class TaxCalculatorTest {

    private final TaxCalculator calculator = new TaxCalculator();

    @Test
    void taxableIncomeNeverGoesNegative() {
        assertThat(calculator.taxableIncome(new BigDecimal("3000"), new BigDecimal("315")))
                .isEqualByComparingTo("0.00");
    }

    @Test
    void appliesBracketBoundaries() {
        assertThat(calculator.tax(new BigDecimal("3000"))).isEqualByComparingTo("90.00");
        assertThat(calculator.tax(new BigDecimal("3000.01"))).isEqualByComparingTo("90.00");
        assertThat(calculator.tax(new BigDecimal("12000"))).isEqualByComparingTo("990.00");
        assertThat(calculator.tax(new BigDecimal("25000"))).isEqualByComparingTo("3590.00");
        assertThat(calculator.tax(new BigDecimal("35000"))).isEqualByComparingTo("6090.00");
        assertThat(calculator.tax(new BigDecimal("40000"))).isEqualByComparingTo("7590.00");
    }
}
