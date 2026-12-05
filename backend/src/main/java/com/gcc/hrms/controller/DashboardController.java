package com.gcc.hrms.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gcc.hrms.common.ApiResponse;
import com.gcc.hrms.dto.DashboardCharts;
import com.gcc.hrms.dto.DashboardSummary;
import com.gcc.hrms.entity.Department;
import com.gcc.hrms.entity.Employee;
import com.gcc.hrms.entity.Performance;
import com.gcc.hrms.entity.SalaryRecord;
import com.gcc.hrms.mapper.DepartmentMapper;
import com.gcc.hrms.mapper.EmployeeMapper;
import com.gcc.hrms.mapper.PerformanceMapper;
import com.gcc.hrms.mapper.SalaryRecordMapper;
import com.gcc.hrms.security.CurrentUser;
import com.gcc.hrms.security.LoginUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final EmployeeMapper employeeMapper;
    private final DepartmentMapper departmentMapper;
    private final SalaryRecordMapper salaryRecordMapper;
    private final PerformanceMapper performanceMapper;

    public DashboardController(EmployeeMapper employeeMapper,
                               DepartmentMapper departmentMapper,
                               SalaryRecordMapper salaryRecordMapper,
                               PerformanceMapper performanceMapper) {
        this.employeeMapper = employeeMapper;
        this.departmentMapper = departmentMapper;
        this.salaryRecordMapper = salaryRecordMapper;
        this.performanceMapper = performanceMapper;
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

    @GetMapping("/charts")
    public ApiResponse<DashboardCharts> charts() {
        LoginUser viewer = CurrentUser.get();
        String month = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        Long scope = managerScope(viewer);
        boolean salaryVisible = scope == null || managerSalaryVisible(scope);

        List<Employee> employees = employeeMapper.selectList(new LambdaQueryWrapper<Employee>()
                .eq(scope != null, Employee::getDepartmentId, scope));
        Map<Long, Department> departments = departmentMapper.selectList(null).stream()
                .collect(Collectors.toMap(Department::getId, java.util.function.Function.identity()));

        List<DashboardCharts.Segment> headcount = employees.stream()
                .filter(employee -> "ACTIVE".equals(employee.getStatus()))
                .collect(Collectors.groupingBy(Employee::getDepartmentId, LinkedHashMap::new, Collectors.counting()))
                .entrySet().stream()
                .map(entry -> new DashboardCharts.Segment(
                        nameOf(departments, entry.getKey()), BigDecimal.valueOf(entry.getValue())))
                .toList();

        List<Performance> performances = performanceMapper.selectList(
                new LambdaQueryWrapper<Performance>().eq(Performance::getMonth, month));
        Set<Long> scopedIds = employees.stream().map(Employee::getId).collect(Collectors.toSet());
        List<DashboardCharts.Segment> grades = performances.stream()
                .filter(record -> scopedIds.contains(record.getEmployeeId()))
                .collect(Collectors.groupingBy(Performance::getGrade, LinkedHashMap::new, Collectors.counting()))
                .entrySet().stream()
                .map(entry -> new DashboardCharts.Segment(entry.getKey() + " 级", BigDecimal.valueOf(entry.getValue())))
                .toList();

        List<DashboardCharts.Segment> departmentSalary = List.of();
        List<DashboardCharts.Segment> trend = List.of();
        if (salaryVisible) {
            List<SalaryRecord> current = salaryRecordMapper.selectList(
                    new LambdaQueryWrapper<SalaryRecord>().eq(SalaryRecord::getMonth, month));
            List<SalaryRecord> visible = current.stream()
                    .filter(record -> scopedIds.contains(record.getEmployeeId()))
                    .toList();
            Map<Long, Employee> employeesById = employees.stream()
                    .collect(Collectors.toMap(Employee::getId, java.util.function.Function.identity()));
            departmentSalary = visible.stream()
                    .filter(record -> employeesById.containsKey(record.getEmployeeId()))
                    .collect(Collectors.groupingBy(
                            record -> employeesById.get(record.getEmployeeId()).getDepartmentId(),
                            LinkedHashMap::new,
                            Collectors.reducing(BigDecimal.ZERO, SalaryRecord::getNetSalary, BigDecimal::add)))
                    .entrySet().stream()
                    .map(entry -> new DashboardCharts.Segment(
                            nameOf(departments, entry.getKey()), entry.getValue()))
                    .toList();
            trend = salaryTrend(scopedIds);
        }

        return ApiResponse.ok(new DashboardCharts(headcount, grades, departmentSalary, trend));
    }

    private List<DashboardCharts.Segment> salaryTrend(Set<Long> scopedIds) {
        YearMonth now = YearMonth.now();
        List<DashboardCharts.Segment> result = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            String month = now.minusMonths(i).format(DateTimeFormatter.ofPattern("yyyy-MM"));
            BigDecimal total = salaryRecordMapper.selectList(
                            new LambdaQueryWrapper<SalaryRecord>().eq(SalaryRecord::getMonth, month))
                    .stream()
                    .filter(record -> scopedIds.contains(record.getEmployeeId()))
                    .map(SalaryRecord::getNetSalary)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            result.add(new DashboardCharts.Segment(month, total));
        }
        return result;
    }

    private String nameOf(Map<Long, Department> departments, Long id) {
        Department department = departments.get(id);
        return department == null ? "未分配" : department.getName();
    }
}
