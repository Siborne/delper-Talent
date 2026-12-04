package com.gcc.hrms.salary;

import com.gcc.hrms.entity.Employee;
import com.gcc.hrms.entity.PositionType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class SalaryService {

    private static final BigDecimal SOCIAL_INSURANCE_RATE = new BigDecimal("0.105");

    private final TaxCalculator taxCalculator;

    public SalaryService(TaxCalculator taxCalculator) {
        this.taxCalculator = taxCalculator;
    }

    public SalaryCalculation calculate(Employee employee, BigDecimal score) {
        if (employee.getBaseSalary() == null || employee.getBaseSalary().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("基本工资不能为负数");
        }

        boolean performanceMissing = score == null;
        PerformanceGrade grade = performanceMissing
                ? PerformanceGrade.B
                : PerformanceGrade.fromScore(score);
        SalaryCalculator calculator = PositionType.valueOf(employee.getPositionType()).createCalculator();

        BigDecimal base = money(employee.getBaseSalary());
        BigDecimal allowance = money(calculator.allowance());
        BigDecimal performancePay = money(calculator.performancePay(base, grade.getFactor()));
        BigDecimal gross = money(base.add(allowance).add(performancePay));
        BigDecimal socialInsurance = money(base.multiply(SOCIAL_INSURANCE_RATE));
        BigDecimal taxableIncome = taxCalculator.taxableIncome(gross, socialInsurance);
        BigDecimal tax = taxCalculator.tax(taxableIncome);
        BigDecimal netSalary = money(gross.subtract(socialInsurance).subtract(tax));

        return new SalaryCalculation(
                base,
                allowance,
                performancePay,
                gross,
                socialInsurance,
                taxableIncome,
                tax,
                netSalary,
                performanceMissing
        );
    }

    private BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }
}
