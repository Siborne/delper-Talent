package com.gcc.hrms.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardCharts(
        List<Segment> departmentHeadcount,
        List<Segment> performanceGrades,
        List<Segment> departmentSalary,
        List<Segment> salaryTrend
) {

    public record Segment(String name, BigDecimal value) {
    }
}
