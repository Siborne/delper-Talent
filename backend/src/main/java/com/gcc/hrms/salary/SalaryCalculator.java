package com.gcc.hrms.salary;

import java.math.BigDecimal;

public interface SalaryCalculator {

    BigDecimal allowance();

    BigDecimal performancePay(BigDecimal baseSalary, BigDecimal performanceFactor);
}
