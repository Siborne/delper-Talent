package com.gcc.hrms.dto;

import java.math.BigDecimal;
import java.util.Map;

public record PerformanceStats(
        long total,
        BigDecimal averageScore,
        Map<String, Long> gradeCounts
) {
}
