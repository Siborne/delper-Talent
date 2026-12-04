package com.gcc.hrms.salary;

import com.gcc.hrms.common.BusinessException;

import java.math.BigDecimal;

public enum PerformanceGrade {

    S("S", new BigDecimal("1.20")),
    A("A", new BigDecimal("1.10")),
    B("B", new BigDecimal("1.00")),
    C("C", new BigDecimal("0.80")),
    D("D", new BigDecimal("0.60"));

    private final String label;
    private final BigDecimal factor;

    PerformanceGrade(String label, BigDecimal factor) {
        this.label = label;
        this.factor = factor;
    }

    public String getLabel() {
        return label;
    }

    public BigDecimal getFactor() {
        return factor;
    }

    public static PerformanceGrade fromScore(BigDecimal score) {
        if (score == null || score.compareTo(BigDecimal.ZERO) < 0 || score.compareTo(new BigDecimal("100")) > 0) {
            throw new BusinessException("绩效分必须在 0 到 100 之间");
        }
        int value = score.intValue();
        if (value >= 90) {
            return S;
        }
        if (value >= 80) {
            return A;
        }
        if (value >= 70) {
            return B;
        }
        if (value >= 60) {
            return C;
        }
        return D;
    }
}
