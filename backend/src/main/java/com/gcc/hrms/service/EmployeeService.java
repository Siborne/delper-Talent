package com.gcc.hrms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.gcc.hrms.common.BusinessException;
import com.gcc.hrms.common.PageResult;
import com.gcc.hrms.dto.EmployeeRequest;
import com.gcc.hrms.dto.EmployeeView;
import com.gcc.hrms.entity.Department;
import com.gcc.hrms.entity.Employee;
import com.gcc.hrms.entity.PositionType;
import com.gcc.hrms.mapper.DepartmentMapper;
import com.gcc.hrms.mapper.EmployeeMapper;
import com.gcc.hrms.mapper.PerformanceMapper;
import com.gcc.hrms.mapper.SalaryRecordMapper;
import com.gcc.hrms.entity.Performance;
import com.gcc.hrms.entity.SalaryRecord;
import com.gcc.hrms.security.LoginUser;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class EmployeeService {

    private final EmployeeMapper employeeMapper;
    private final DepartmentMapper departmentMapper;
    private final PerformanceMapper performanceMapper;
    private final SalaryRecordMapper salaryRecordMapper;

    public EmployeeService(EmployeeMapper employeeMapper,
                           DepartmentMapper departmentMapper,
                           PerformanceMapper performanceMapper,
                           SalaryRecordMapper salaryRecordMapper) {
        this.employeeMapper = employeeMapper;
        this.departmentMapper = departmentMapper;
        this.performanceMapper = performanceMapper;
        this.salaryRecordMapper = salaryRecordMapper;
    }

    public PageResult<EmployeeView> page(int page,
                                         int size,
                                         String keyword,
                                         Long departmentId,
                                         String positionType,
                                         String status,
                                         LoginUser viewer) {
        LambdaQueryWrapper<Employee> query = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            query.and(wrapper -> wrapper
                    .like(Employee::getName, keyword)
                    .or()
                    .like(Employee::getEmpNo, keyword));
        }
        if (departmentId != null) {
            query.eq(Employee::getDepartmentId, departmentId);
        }
        if (StringUtils.hasText(positionType)) {
            validatePosition(positionType);
            query.eq(Employee::getPositionType, positionType);
        }
        if (StringUtils.hasText(status)) {
            query.eq(Employee::getStatus, status);
        }
        Long managerDepartmentId = managerDepartmentId(viewer);
        if (managerDepartmentId != null) {
            query.eq(Employee::getDepartmentId, managerDepartmentId);
        } else if ("EMPLOYEE".equals(viewer.role())) {
            if (viewer.employeeId() == null) {
                return new PageResult<>(List.of(), 0, page, size);
            }
            query.eq(Employee::getId, viewer.employeeId());
        }
        query.orderByAsc(Employee::getId);
        IPage<Employee> result = employeeMapper.selectPage(new Page<>(page, size), query);
        Map<Long, Department> departments = departmentMapper.selectList(null).stream()
                .collect(Collectors.toMap(Department::getId, Function.identity()));
        List<EmployeeView> views = result.getRecords().stream()
                .map(employee -> toView(employee, departments.get(employee.getDepartmentId())))
                .toList();
        return new PageResult<>(views, result.getTotal(), result.getCurrent(), result.getSize());
    }

    public EmployeeView get(Long id) {
        Employee employee = require(id);
        return toView(employee, departmentMapper.selectById(employee.getDepartmentId()));
    }

    public EmployeeView get(Long id, LoginUser viewer) {
        Employee employee = require(id);
        if (!canView(employee, viewer)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "没有查看该员工的权限");
        }
        return toView(employee, departmentMapper.selectById(employee.getDepartmentId()));
    }

    @Transactional
    public EmployeeView create(EmployeeRequest request) {
        validatePosition(request.positionType());
        Department department = requireDepartment(request.departmentId());
        Employee employee = new Employee();
        apply(employee, request);
        employee.setEmpNo("TEMP");
        employee.setStatus("ACTIVE");
        employeeMapper.insert(employee);
        employee.setEmpNo("EMP%04d".formatted(employee.getId()));
        employeeMapper.updateById(employee);
        return toView(employee, department);
    }

    @Transactional
    public EmployeeView update(Long id, EmployeeRequest request) {
        validatePosition(request.positionType());
        Employee employee = require(id);
        Department department = requireDepartment(request.departmentId());
        apply(employee, request);
        employeeMapper.updateById(employee);
        return toView(employee, department);
    }

    @Transactional
    public void resign(Long id) {
        Employee employee = require(id);
        employee.setStatus("RESIGNED");
        employeeMapper.updateById(employee);
    }

    @Transactional
    public void delete(Long id) {
        Employee employee = require(id);
        Long performances = performanceMapper.selectCount(
                new LambdaQueryWrapper<Performance>().eq(Performance::getEmployeeId, id));
        Long salaries = salaryRecordMapper.selectCount(
                new LambdaQueryWrapper<SalaryRecord>().eq(SalaryRecord::getEmployeeId, id));
        if ((performances != null && performances > 0) || (salaries != null && salaries > 0)) {
            throw new BusinessException("该员工已有绩效或工资记录，请改为离职");
        }
        employeeMapper.deleteById(employee.getId());
    }

    public Employee require(Long id) {
        Employee employee = employeeMapper.selectById(id);
        if (employee == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "员工不存在");
        }
        return employee;
    }

    private void apply(Employee employee, EmployeeRequest request) {
        employee.setName(request.name().trim());
        employee.setGender(request.gender());
        employee.setBirthDate(request.birthDate());
        employee.setPhone(request.phone());
        employee.setEmail(request.email());
        employee.setDepartmentId(request.departmentId());
        employee.setPositionType(request.positionType());
        employee.setHireDate(request.hireDate());
        employee.setBaseSalary(request.baseSalary());
        employee.setAvatarUrl(request.avatarUrl());
    }

    private EmployeeView toView(Employee employee, Department department) {
        PositionType positionType = PositionType.valueOf(employee.getPositionType());
        return new EmployeeView(
                employee.getId(),
                employee.getEmpNo(),
                employee.getName(),
                employee.getGender(),
                employee.getBirthDate(),
                employee.getPhone(),
                employee.getEmail(),
                employee.getDepartmentId(),
                department == null ? null : department.getName(),
                employee.getPositionType(),
                positionType.getLabel(),
                employee.getHireDate(),
                employee.getStatus(),
                employee.getBaseSalary(),
                employee.getAvatarUrl()
        );
    }

    private Department requireDepartment(Long id) {
        Department department = departmentMapper.selectById(id);
        if (department == null) {
            throw new BusinessException("部门不存在");
        }
        return department;
    }

    private void validatePosition(String positionType) {
        try {
            PositionType.valueOf(positionType);
        } catch (IllegalArgumentException ex) {
            throw new BusinessException("岗位类型不正确");
        }
    }

    private boolean canView(Employee employee, LoginUser viewer) {
        Long managerDepartmentId = managerDepartmentId(viewer);
        if (managerDepartmentId != null) {
            return managerDepartmentId.equals(employee.getDepartmentId());
        }
        if ("EMPLOYEE".equals(viewer.role())) {
            return viewer.employeeId() != null && viewer.employeeId().equals(employee.getId());
        }
        return "ADMIN".equals(viewer.role()) || "HR".equals(viewer.role());
    }

    private Long managerDepartmentId(LoginUser viewer) {
        if (!"MANAGER".equals(viewer.role()) || viewer.employeeId() == null) {
            return null;
        }
        return departmentMapper.selectList(null).stream()
                .filter(department -> viewer.employeeId().equals(department.getManagerEmployeeId()))
                .map(Department::getId)
                .findFirst()
                .orElse(-1L);
    }
}
