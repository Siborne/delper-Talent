package com.gcc.hrms.entity;

import com.gcc.hrms.salary.AdminStaffSalaryCalculator;
import com.gcc.hrms.salary.DeveloperSalaryCalculator;
import com.gcc.hrms.salary.ProductManagerSalaryCalculator;
import com.gcc.hrms.salary.SalaryCalculator;
import com.gcc.hrms.salary.TesterSalaryCalculator;

import java.math.BigDecimal;
import java.util.function.Supplier;

public enum PositionType {

    DEVELOPER("开发工程师", DeveloperSalaryCalculator::new),
    TESTER("测试工程师", TesterSalaryCalculator::new),
    PRODUCT_MANAGER("产品经理", ProductManagerSalaryCalculator::new),
    ADMIN_STAFF("行政专员", AdminStaffSalaryCalculator::new);

    private final String label;
    private final Supplier<SalaryCalculator> calculatorFactory;

    PositionType(String label, Supplier<SalaryCalculator> calculatorFactory) {
        this.label = label;
        this.calculatorFactory = calculatorFactory;
    }

    public String getLabel() {
        return label;
    }

    public SalaryCalculator createCalculator() {
        return calculatorFactory.get();
    }

    public BigDecimal allowance() {
        return createCalculator().allowance();
    }
}
