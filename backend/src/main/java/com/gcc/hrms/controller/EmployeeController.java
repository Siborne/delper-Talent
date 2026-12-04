package com.gcc.hrms.controller;

import com.gcc.hrms.common.ApiResponse;
import com.gcc.hrms.common.PageResult;
import com.gcc.hrms.dto.EmployeeRequest;
import com.gcc.hrms.dto.EmployeeView;
import com.gcc.hrms.security.CurrentUser;
import com.gcc.hrms.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public ApiResponse<PageResult<EmployeeView>> page(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long departmentId,
            @RequestParam(required = false) String positionType,
            @RequestParam(required = false) String status) {
        return ApiResponse.ok(employeeService.page(
                page, size, keyword, departmentId, positionType, status, CurrentUser.get()));
    }

    @GetMapping("/{id}")
    public ApiResponse<EmployeeView> get(@PathVariable Long id) {
        return ApiResponse.ok(employeeService.get(id, CurrentUser.get()));
    }

    @PostMapping
    public ApiResponse<EmployeeView> create(@Valid @RequestBody EmployeeRequest request) {
        CurrentUser.requireRole("ADMIN", "HR");
        return ApiResponse.ok(employeeService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<EmployeeView> update(@PathVariable Long id, @Valid @RequestBody EmployeeRequest request) {
        CurrentUser.requireRole("ADMIN", "HR");
        return ApiResponse.ok(employeeService.update(id, request));
    }

    @PostMapping("/{id}/resign")
    public ApiResponse<Void> resign(@PathVariable Long id) {
        CurrentUser.requireRole("ADMIN", "HR");
        employeeService.resign(id);
        return ApiResponse.ok();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        CurrentUser.requireRole("ADMIN", "HR");
        employeeService.delete(id);
        return ApiResponse.ok();
    }
}
