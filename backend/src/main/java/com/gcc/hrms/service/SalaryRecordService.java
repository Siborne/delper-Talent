package com.gcc.hrms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gcc.hrms.common.BusinessException;
import com.gcc.hrms.dto.SalarySummary;
import com.gcc.hrms.dto.SalaryView;
import com.gcc.hrms.entity.Department;
import com.gcc.hrms.entity.Employee;
import com.gcc.hrms.entity.PositionType;
import com.gcc.hrms.entity.SalaryRecord;
import com.gcc.hrms.mapper.DepartmentMapper;
import com.gcc.hrms.mapper.EmployeeMapper;
import com.gcc.hrms.mapper.SalaryRecordMapper;
import com.gcc.hrms.salary.SalaryCalculation;
import com.gcc.hrms.salary.SalaryService;
import com.gcc.hrms.security.LoginUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SalaryRecordService {

    private final SalaryRecordMapper salaryRecordMapper;
    private final EmployeeMapper employeeMapper;
    private final DepartmentMapper departmentMapper;
    private final PerformanceService performanceService;
    private final SalaryService salaryService;

    public SalaryRecordService(SalaryRecordMapper salaryRecordMapper,
                               EmployeeMapper employeeMapper,
                               DepartmentMapper departmentMapper,
                               PerformanceService performanceService,
                               SalaryService salaryService) {
        this.salaryRecordMapper = salaryRecordMapper;
        this.employeeMapper = employeeMapper;
        this.departmentMapper = departmentMapper;
        this.performanceService = performanceService;
        this.salaryService = salaryService;
    }

    @Transactional
    public int generate(String month) {
        List<Employee> employees = employeeMapper.selectList(new LambdaQueryWrapper<Employee>()
                .eq(Employee::getStatus, "ACTIVE"));
        if (employees.isEmpty()) {
            throw new BusinessException("没有在职员工，无法生成工资");
        }
        salaryRecordMapper.delete(new LambdaQueryWrapper<SalaryRecord>()
                .eq(SalaryRecord::getMonth, month));
        for (Employee employee : employees) {
            SalaryCalculation calculation = salaryService.calculate(
                    employee, performanceService.scoreOf(employee.getId(), month));
            SalaryRecord record = new SalaryRecord();
            record.setEmployeeId(employee.getId());
            record.setMonth(month);
            record.setBaseSalary(calculation.baseSalary());
            record.setPositionAllowance(calculation.positionAllowance());
            record.setPerformancePay(calculation.performancePay());
            record.setGrossSalary(calculation.grossSalary());
            record.setSocialInsurance(calculation.socialInsurance());
            record.setTaxableIncome(calculation.taxableIncome());
            record.setTax(calculation.tax());
            record.setNetSalary(calculation.netSalary());
            record.setPerformanceMissing(calculation.performanceMissing());
            salaryRecordMapper.insert(record);
        }
        return employees.size();
    }

    public List<SalaryView> list(String month, Long employeeId, LoginUser user) {
        LambdaQueryWrapper<SalaryRecord> query = new LambdaQueryWrapper<>();
        if (month != null && !month.isBlank()) {
            query.eq(SalaryRecord::getMonth, month);
        }
        if (employeeId != null) {
            query.eq(SalaryRecord::getEmployeeId, employeeId);
        }
        if ("EMPLOYEE".equals(user.role())) {
            if (user.employeeId() == null) {
                return List.of();
            }
            query.eq(SalaryRecord::getEmployeeId, user.employeeId());
        }
        query.orderByDesc(SalaryRecord::getMonth).orderByAsc(SalaryRecord::getEmployeeId);
        List<SalaryRecord> records = salaryRecordMapper.selectList(query);
        Map<Long, Employee> employees = employeeMapper.selectList(null).stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));
        Map<Long, Department> departments = departmentMapper.selectList(null).stream()
                .collect(Collectors.toMap(Department::getId, Function.identity()));
        return records.stream()
                .filter(record -> visible(record, user, employees, departments))
                .map(record -> toView(record, employees.get(record.getEmployeeId()), departments))
                .toList();
    }

    public SalarySummary summary(String month, LoginUser user) {
        List<SalaryRecord> records = salaryRecordMapper.selectList(
                new LambdaQueryWrapper<SalaryRecord>().eq(SalaryRecord::getMonth, month));
        Map<Long, Employee> employees = employeeMapper.selectList(null).stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));
        Map<Long, Department> departments = departmentMapper.selectList(null).stream()
                .collect(Collectors.toMap(Department::getId, Function.identity()));
        List<SalaryRecord> visible = records.stream()
                .filter(record -> visible(record, user, employees, departments))
                .toList();
        BigDecimal gross = visible.stream().map(SalaryRecord::getGrossSalary).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal net = visible.stream().map(SalaryRecord::getNetSalary).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tax = visible.stream().map(SalaryRecord::getTax).reduce(BigDecimal.ZERO, BigDecimal::add);
        Map<Long, List<SalaryRecord>> byDepartment = visible.stream()
                .filter(record -> employees.containsKey(record.getEmployeeId()))
                .collect(Collectors.groupingBy(record -> employees.get(record.getEmployeeId()).getDepartmentId()));
        List<SalarySummary.DepartmentSalary> departmentSalaries = byDepartment.entrySet().stream()
                .map(entry -> {
                    Department department = departments.get(entry.getKey());
                    BigDecimal total = entry.getValue().stream()
                            .map(SalaryRecord::getNetSalary)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new SalarySummary.DepartmentSalary(
                            entry.getKey(),
                            department == null ? "未分配" : department.getName(),
                            entry.getValue().size(),
                            total
                    );
                }).toList();
        return new SalarySummary(month, visible.size(), gross, net, tax, departmentSalaries);
    }

    public SalaryView findMine(String month, LoginUser user) {
        if (user.employeeId() == null) {
            throw new BusinessException("当前账号未关联员工");
        }
        List<SalaryView> records = list(month, user.employeeId(), user);
        if (records.isEmpty()) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "该月工资单不存在");
        }
        return records.getFirst();
    }

    private boolean visible(SalaryRecord record,
                            LoginUser user,
                            Map<Long, Employee> employees,
                            Map<Long, Department> departments) {
        return switch (user.role()) {
            case "ADMIN", "HR" -> true;
            case "MANAGER" -> {
                Employee employee = employees.get(record.getEmployeeId());
                Department department = employee == null ? null : departments.get(employee.getDepartmentId());
                yield department != null && department.getManagerEmployeeId() != null
                        && user.employeeId() != null
                        && user.employeeId().equals(department.getManagerEmployeeId());
            }
            case "EMPLOYEE" -> user.employeeId() != null && user.employeeId().equals(record.getEmployeeId());
            default -> false;
        };
    }

    private SalaryView toView(SalaryRecord record, Employee employee, Map<Long, Department> departments) {
        Department department = employee == null ? null : departments.get(employee.getDepartmentId());
        return new SalaryView(
                record.getId(),
                record.getEmployeeId(),
                employee == null ? null : employee.getEmpNo(),
                employee == null ? null : employee.getName(),
                department == null ? null : department.getName(),
                employee == null ? null : PositionType.valueOf(employee.getPositionType()).getLabel(),
                record.getMonth(),
                record.getBaseSalary(),
                record.getPositionAllowance(),
                record.getPerformancePay(),
                record.getGrossSalary(),
                record.getSocialInsurance(),
                record.getTaxableIncome(),
                record.getTax(),
                record.getNetSalary(),
                Boolean.TRUE.equals(record.getPerformanceMissing())
        );
    }
}
