package com.gcc.hrms.controller;

import com.gcc.hrms.common.ApiResponse;
import com.gcc.hrms.dto.PerformanceRequest;
import com.gcc.hrms.dto.PerformanceStats;
import com.gcc.hrms.dto.PerformanceView;
import com.gcc.hrms.security.CurrentUser;
import com.gcc.hrms.service.PerformanceService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/performances")
public class PerformanceController {

    private final PerformanceService performanceService;

    public PerformanceController(PerformanceService performanceService) {
        this.performanceService = performanceService;
    }

    @GetMapping
    public ApiResponse<List<PerformanceView>> list(
            @RequestParam(required = false) String month,
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) String grade,
            @RequestParam(required = false) Long departmentId) {
        return ApiResponse.ok(performanceService.list(
                month, employeeId, grade, departmentId, CurrentUser.get()));
    }

    @PostMapping
    public ApiResponse<PerformanceView> save(@Valid @RequestBody PerformanceRequest request) {
        return ApiResponse.ok(performanceService.save(request, CurrentUser.get()));
    }

    @GetMapping("/stats")
    public ApiResponse<PerformanceStats> stats(
            @RequestParam(required = false) String month,
            @RequestParam(required = false) Long departmentId) {
        return ApiResponse.ok(performanceService.stats(month, departmentId, CurrentUser.get()));
    }
}
