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
import com.gcc.hrms.security.CurrentUser;
import com.gcc.hrms.security.LoginUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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
        LoginUser viewer = CurrentUser.get();
        String month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));

        if ("EMPLOYEE".equals(viewer.role())) {
            return ApiResponse.ok(employeeSummary(viewer, month));
        }

        Long scope = managerScope(viewer);
        LambdaQueryWrapper<Employee> employeeQuery = new LambdaQueryWrapper<>();
        if (scope != null) {
            employeeQuery.eq(Employee::getDepartmentId, scope);
        }
        long employeeCount = employeeMapper.selectCount(employeeQuery);
        long activeCount = employeeMapper.selectCount(new LambdaQueryWrapper<Employee>()
                .eq(Employee::getStatus, "ACTIVE")
                .eq(scope != null, Employee::getDepartmentId, scope));
        long departmentCount = departmentMapper.selectCount(scope == null
                ? null
                : new LambdaQueryWrapper<Department>().eq(Department::getId, scope));

        List<SalaryRecord> salaries = salaryRecordMapper.selectList(
                new LambdaQueryWrapper<SalaryRecord>().eq(SalaryRecord::getMonth, month));
        if (scope != null) {
            Set<Long> scopedEmployees = employeeMapper.selectList(
                            new LambdaQueryWrapper<Employee>().eq(Employee::getDepartmentId, scope))
                    .stream()
                    .map(Employee::getId)
                    .collect(Collectors.toSet());
            salaries = salaries.stream()
                    .filter(record -> scopedEmployees.contains(record.getEmployeeId()))
                    .toList();
        }
        boolean salaryVisible = scope == null || managerSalaryVisible(scope);
        BigDecimal totalNet = salaryVisible
                ? salaries.stream()
                        .map(SalaryRecord::getNetSalary)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                : BigDecimal.ZERO;
        long pending = Math.max(0, activeCount - salaries.size());
        return ApiResponse.ok(new DashboardSummary(
                employeeCount,
                activeCount,
                departmentCount,
                pending,
                totalNet,
                salaryVisible
        ));
    }

    private DashboardSummary employeeSummary(LoginUser viewer, String month) {
        if (viewer.employeeId() == null) {
            return new DashboardSummary(0, 0, 0, 0, BigDecimal.ZERO, true);
        }
        Employee employee = employeeMapper.selectById(viewer.employeeId());
        long active = employee != null && "ACTIVE".equals(employee.getStatus()) ? 1 : 0;
        BigDecimal myNet = salaryRecordMapper.selectList(new LambdaQueryWrapper<SalaryRecord>()
                        .eq(SalaryRecord::getMonth, month)
                        .eq(SalaryRecord::getEmployeeId, viewer.employeeId()))
                .stream()
                .map(SalaryRecord::getNetSalary)
                .findFirst()
                .orElse(BigDecimal.ZERO);
        return new DashboardSummary(1, active, 0, 0, myNet, true);
    }

    private Long managerScope(LoginUser viewer) {
        if (!"MANAGER".equals(viewer.role()) || viewer.employeeId() == null) {
            return null;
        }
        return departmentMapper.selectList(null).stream()
                .filter(department -> viewer.employeeId().equals(department.getManagerEmployeeId()))
                .map(Department::getId)
                .findFirst()
                .orElse(-1L);
    }

    private boolean managerSalaryVisible(Long departmentId) {
        Department department = departmentMapper.selectById(departmentId);
        return department != null && Boolean.TRUE.equals(department.getAllowManagerSalaryView());
    }
}
