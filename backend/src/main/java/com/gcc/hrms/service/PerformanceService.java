package com.gcc.hrms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gcc.hrms.common.BusinessException;
import com.gcc.hrms.dto.PerformanceRequest;
import com.gcc.hrms.dto.PerformanceStats;
import com.gcc.hrms.dto.PerformanceView;
import com.gcc.hrms.entity.Department;
import com.gcc.hrms.entity.Employee;
import com.gcc.hrms.entity.Performance;
import com.gcc.hrms.entity.SysUser;
import com.gcc.hrms.mapper.DepartmentMapper;
import com.gcc.hrms.mapper.EmployeeMapper;
import com.gcc.hrms.mapper.PerformanceMapper;
import com.gcc.hrms.mapper.SysUserMapper;
import com.gcc.hrms.salary.PerformanceGrade;
import com.gcc.hrms.security.LoginUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PerformanceService {

    private final PerformanceMapper performanceMapper;
    private final EmployeeMapper employeeMapper;
    private final DepartmentMapper departmentMapper;
    private final SysUserMapper userMapper;

    public PerformanceService(PerformanceMapper performanceMapper,
                              EmployeeMapper employeeMapper,
                              DepartmentMapper departmentMapper,
                              SysUserMapper userMapper) {
        this.performanceMapper = performanceMapper;
        this.employeeMapper = employeeMapper;
        this.departmentMapper = departmentMapper;
        this.userMapper = userMapper;
    }

    public List<PerformanceView> list(String month,
                                      Long employeeId,
                                      String grade,
                                      Long departmentId,
                                      LoginUser user) {
        LambdaQueryWrapper<Performance> query = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(month)) {
            query.eq(Performance::getMonth, month);
        }
        if (employeeId != null) {
            query.eq(Performance::getEmployeeId, employeeId);
        }
        if (StringUtils.hasText(grade)) {
            query.eq(Performance::getGrade, grade);
        }
        query.orderByDesc(Performance::getMonth).orderByAsc(Performance::getEmployeeId);
        List<Performance> records = performanceMapper.selectList(query);
        Map<Long, Employee> employees = employeeMapper.selectList(null).stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));
        Map<Long, Department> departments = departmentMapper.selectList(null).stream()
                .collect(Collectors.toMap(Department::getId, Function.identity()));
        Map<Long, SysUser> reviewers = userMapper.selectList(null).stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));

        return records.stream()
                .filter(record -> canRead(record, user, employees))
                .filter(record -> departmentId == null
                        || (employees.get(record.getEmployeeId()) != null
                        && departmentId.equals(employees.get(record.getEmployeeId()).getDepartmentId())))
                .map(record -> {
                    Employee employee = employees.get(record.getEmployeeId());
                    Department department = employee == null ? null : departments.get(employee.getDepartmentId());
                    SysUser reviewer = reviewers.get(record.getReviewerUserId());
                    return new PerformanceView(
                            record.getId(),
                            record.getEmployeeId(),
                            employee == null ? null : employee.getEmpNo(),
                            employee == null ? null : employee.getName(),
                            department == null ? null : department.getName(),
                            record.getMonth(),
                            record.getScore(),
                            record.getGrade(),
                            reviewer == null ? null : reviewer.getDisplayName(),
                            record.getComment()
                    );
                }).toList();
    }

    @Transactional
    public PerformanceView save(PerformanceRequest request, LoginUser user) {
        Employee employee = employeeMapper.selectById(request.employeeId());
        if (employee == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "员工不存在");
        }
        if ("MANAGER".equals(user.role())) {
            Department department = departmentMapper.selectById(employee.getDepartmentId());
            if (department == null || !user.id().equals(managerUserId(department))) {
                throw new BusinessException(HttpStatus.FORBIDDEN, "只能录入本部门绩效");
            }
        } else if (!"ADMIN".equals(user.role()) && !"HR".equals(user.role())) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "没有录入绩效的权限");
        }

        PerformanceGrade grade = PerformanceGrade.fromScore(request.score());
        Performance record = performanceMapper.selectOne(new LambdaQueryWrapper<Performance>()
                .eq(Performance::getEmployeeId, request.employeeId())
                .eq(Performance::getMonth, request.month()));
        if (record == null) {
            record = new Performance();
            record.setEmployeeId(request.employeeId());
            record.setMonth(request.month());
        }
        record.setScore(request.score());
        record.setGrade(grade.getLabel());
        record.setReviewerUserId(user.id());
        record.setComment(request.comment());
        if (record.getId() == null) {
            performanceMapper.insert(record);
        } else {
            performanceMapper.updateById(record);
        }
        Long savedId = record.getId();
        return list(request.month(), request.employeeId(), null, null, user).stream()
                .filter(view -> view.id().equals(savedId))
                .findFirst()
                .orElseThrow();
    }

    public PerformanceStats stats(String month, Long departmentId, LoginUser user) {
        List<Performance> records = performanceMapper.selectList(new LambdaQueryWrapper<Performance>()
                .eq(StringUtils.hasText(month), Performance::getMonth, month));
        Map<Long, Employee> employees = employeeMapper.selectList(null).stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));
        List<Performance> visible = records.stream()
                .filter(record -> canRead(record, user, employees))
                .filter(record -> departmentId == null
                        || (employees.get(record.getEmployeeId()) != null
                        && departmentId.equals(employees.get(record.getEmployeeId()).getDepartmentId())))
                .toList();

        Map<String, Long> counts = new LinkedHashMap<>();
        for (PerformanceGrade grade : PerformanceGrade.values()) {
            counts.put(grade.getLabel(), 0L);
        }
        BigDecimal total = BigDecimal.ZERO;
        for (Performance record : visible) {
            counts.merge(record.getGrade(), 1L, Long::sum);
            total = total.add(record.getScore());
        }
        BigDecimal average = visible.isEmpty()
                ? BigDecimal.ZERO
                : total.divide(BigDecimal.valueOf(visible.size()), 2, RoundingMode.HALF_UP);
        return new PerformanceStats(visible.size(), average, counts);
    }

    public BigDecimal scoreOf(Long employeeId, String month) {
        Performance record = performanceMapper.selectOne(new LambdaQueryWrapper<Performance>()
                .eq(Performance::getEmployeeId, employeeId)
                .eq(Performance::getMonth, month));
        return record == null ? null : record.getScore();
    }

    private boolean canRead(Performance record, LoginUser user, Map<Long, Employee> employees) {
        return switch (user.role()) {
            case "ADMIN", "HR" -> true;
            case "MANAGER" -> {
                Employee employee = employees.get(record.getEmployeeId());
                if (employee == null) {
                    yield false;
                }
                Department department = departmentMapper.selectById(employee.getDepartmentId());
                yield department != null && user.id().equals(managerUserId(department));
            }
            case "EMPLOYEE" -> user.employeeId() != null && user.employeeId().equals(record.getEmployeeId());
            default -> false;
        };
    }

    private Long managerUserId(Department department) {
        if (department.getManagerEmployeeId() == null) {
            return null;
        }
        SysUser manager = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getEmployeeId, department.getManagerEmployeeId()));
        return manager == null ? null : manager.getId();
    }
}
