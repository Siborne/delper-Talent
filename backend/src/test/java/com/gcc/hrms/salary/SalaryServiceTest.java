package com.gcc.hrms.salary;

import com.gcc.hrms.entity.Employee;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class SalaryServiceTest {

    private final SalaryService salaryService = new SalaryService(new TaxCalculator());

    @Test
    void developerWithScore92GetsAllowanceAndPerformancePay() {
        Employee employee = employee("DEVELOPER", "10000.00");

        SalaryCalculation result = salaryService.calculate(employee, new BigDecimal("92"));

        assertThat(result.positionAllowance()).isEqualByComparingTo("1500.00");
        assertThat(result.performancePay()).isEqualByComparingTo("2400.00");
        assertThat(result.grossSalary()).isEqualByComparingTo("13900.00");
        assertThat(result.socialInsurance()).isEqualByComparingTo("1050.00");
        assertThat(result.netSalary()).isGreaterThan(BigDecimal.ZERO);
    }

    @Test
    void missingPerformanceFallsBackToGradeBAndIsFlagged() {
        Employee employee = employee("TESTER", "10000.00");

        SalaryCalculation result = salaryService.calculate(employee, null);

        assertThat(result.performanceMissing()).isTrue();
        assertThat(result.performancePay()).isEqualByComparingTo("1500.00");
    }

    @Test
    void performanceGradeBoundariesAreInclusiveAtLowerBound() {
        assertThat(PerformanceGrade.fromScore(new BigDecimal("90"))).isEqualTo(PerformanceGrade.S);
        assertThat(PerformanceGrade.fromScore(new BigDecimal("80"))).isEqualTo(PerformanceGrade.A);
        assertThat(PerformanceGrade.fromScore(new BigDecimal("70"))).isEqualTo(PerformanceGrade.B);
        assertThat(PerformanceGrade.fromScore(new BigDecimal("60"))).isEqualTo(PerformanceGrade.C);
        assertThat(PerformanceGrade.fromScore(new BigDecimal("59.99"))).isEqualTo(PerformanceGrade.D);
    }

    @Test
    void taxIsZeroWhenIncomeIsBelowThreshold() {
        TaxCalculator calculator = new TaxCalculator();

        assertThat(calculator.taxableIncome(new BigDecimal("4000"), new BigDecimal("400")))
                .isEqualByComparingTo("0.00");
        assertThat(calculator.tax(new BigDecimal("0"))).isEqualByComparingTo("0.00");
    }

    private Employee employee(String positionType, String baseSalary) {
        Employee employee = new Employee();
        employee.setPositionType(positionType);
        employee.setBaseSalary(new BigDecimal(baseSalary));
        return employee;
    }
}
