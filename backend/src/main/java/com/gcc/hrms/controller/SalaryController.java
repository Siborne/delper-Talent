package com.gcc.hrms.controller;

import com.gcc.hrms.common.ApiResponse;
import com.gcc.hrms.dto.SalaryAdjustmentRequest;
import com.gcc.hrms.dto.SalaryRequest;
import com.gcc.hrms.dto.SalarySummary;
import com.gcc.hrms.dto.SalaryView;
import com.gcc.hrms.security.CurrentUser;
import com.gcc.hrms.service.SalaryRecordService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/salaries")
public class SalaryController {

    private final SalaryRecordService salaryRecordService;

    public SalaryController(SalaryRecordService salaryRecordService) {
        this.salaryRecordService = salaryRecordService;
    }

    @GetMapping
    public ApiResponse<List<SalaryView>> list(
            @RequestParam(required = false) String month,
            @RequestParam(required = false) Long employeeId) {
        return ApiResponse.ok(salaryRecordService.list(month, employeeId, CurrentUser.get()));
    }

    @PostMapping
    public ApiResponse<Map<String, Object>> generate(@Valid @RequestBody SalaryRequest request) {
        CurrentUser.requireRole("ADMIN", "HR");
        int count = salaryRecordService.generate(request.month());
        return ApiResponse.ok(Map.of("month", request.month(), "generated", count));
    }

    @GetMapping("/summary")
    public ApiResponse<SalarySummary> summary(@RequestParam String month) {
        CurrentUser.requireRole("ADMIN", "HR", "MANAGER");
        return ApiResponse.ok(salaryRecordService.summary(month, CurrentUser.get()));
    }

    @PutMapping("/{id}/adjustment")
    public ApiResponse<SalaryView> adjust(@PathVariable Long id,
                                          @Valid @RequestBody SalaryAdjustmentRequest request) {
        CurrentUser.requireRole("ADMIN", "HR");
        return ApiResponse.ok(salaryRecordService.adjust(id, request, CurrentUser.get()));
    }

    @GetMapping("/me")
    public ApiResponse<SalaryView> mine(@RequestParam String month) {
        return ApiResponse.ok(salaryRecordService.findMine(month, CurrentUser.get()));
    }
}
