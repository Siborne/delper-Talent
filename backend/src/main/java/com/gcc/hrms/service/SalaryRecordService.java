package com.gcc.hrms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gcc.hrms.common.BusinessException;
import com.gcc.hrms.dto.SalaryAdjustmentRequest;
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
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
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
            record.setAdjustment(BigDecimal.ZERO);
            salaryRecordMapper.insert(record);
        }
        return employees.size();
    }

    @Transactional
    public SalaryView adjust(Long id, SalaryAdjustmentRequest request, LoginUser user) {
        SalaryRecord record = salaryRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "工资记录不存在");
        }
        BigDecimal adjustment = request.adjustment().setScale(2, RoundingMode.HALF_UP);
        BigDecimal net = record.getGrossSalary()
                .subtract(record.getSocialInsurance())
                .subtract(record.getTax())
                .add(adjustment);
        if (net.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("调整后实发工资不能为负数");
        }
        record.setAdjustment(adjustment);
        record.setAdjustmentReason(StringUtils.hasText(request.reason()) ? request.reason().trim() : null);
        record.setNetSalary(net.setScale(2, RoundingMode.HALF_UP));
        salaryRecordMapper.updateById(record);

        Map<Long, Employee> employees = employeeMapper.selectList(null).stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));
        Map<Long, Department> departments = departmentMapper.selectList(null).stream()
                .collect(Collectors.toMap(Department::getId, Function.identity()));
        return toView(record, employees.get(record.getEmployeeId()), departments);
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
        if ("MANAGER".equals(user.role()) && !managerSalaryVisible(user)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "HR 尚未开放本部门薪资查看权限");
        }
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
                if (!managerSalaryVisible(user)) {
                    yield false;
                }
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

    private boolean managerSalaryVisible(LoginUser user) {
        if (user.employeeId() == null) {
            return false;
        }
        return departmentMapper.selectList(null).stream()
                .anyMatch(department -> user.employeeId().equals(department.getManagerEmployeeId())
                        && Boolean.TRUE.equals(department.getAllowManagerSalaryView()));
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
                Boolean.TRUE.equals(record.getPerformanceMissing()),
                record.getAdjustment() == null ? BigDecimal.ZERO : record.getAdjustment(),
                record.getAdjustmentReason()
        );
    }
}
