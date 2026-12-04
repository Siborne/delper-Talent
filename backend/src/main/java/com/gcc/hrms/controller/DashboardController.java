package com.gcc.hrms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gcc.hrms.common.ApiResponse;
import com.gcc.hrms.dto.DashboardSummary;
import com.gcc.hrms.entity.Department;
import com.gcc.hrms.entity.Employee;
import com.gcc.hrms.entity.SalaryRecord;
import com.gcc.hrms.mapper.DepartmentMapper;
import com.gcc.hrms.mapper.EmployeeMapper;
import com.gcc.hrms.mapper.SalaryRecordMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final EmployeeMapper employeeMapper;
    private final DepartmentMapper departmentMapper;
    private final SalaryRecordMapper salaryRecordMapper;

    public DashboardController(EmployeeMapper employeeMapper,
                               DepartmentMapper departmentMapper,
                               SalaryRecordMapper salaryRecordMapper) {
        this.employeeMapper = employeeMapper;
        this.departmentMapper = departmentMapper;
        this.salaryRecordMapper = salaryRecordMapper;
    }

    @GetMapping("/summary")
    public ApiResponse<DashboardSummary> summary() {
        long employeeCount = employeeMapper.selectCount(null);
        long activeCount = employeeMapper.selectCount(
                new LambdaQueryWrapper<Employee>().eq(Employee::getStatus, "ACTIVE"));
        long departmentCount = departmentMapper.selectCount(null);
        String month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        List<SalaryRecord> salaries = salaryRecordMapper.selectList(
                new LambdaQueryWrapper<SalaryRecord>().eq(SalaryRecord::getMonth, month));
        BigDecimal totalNet = salaries.stream()
                .map(SalaryRecord::getNetSalary)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long pending = Math.max(0, activeCount - salaries.size());
        return ApiResponse.ok(new DashboardSummary(
                employeeCount,
                activeCount,
                departmentCount,
                pending,
                totalNet
        ));
    }
}
