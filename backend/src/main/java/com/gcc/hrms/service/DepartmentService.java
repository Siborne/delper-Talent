package com.gcc.hrms.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.gcc.hrms.common.BusinessException;
import com.gcc.hrms.dto.DepartmentRequest;
import com.gcc.hrms.dto.DepartmentView;
import com.gcc.hrms.entity.Department;
import com.gcc.hrms.entity.Employee;
import com.gcc.hrms.mapper.DepartmentMapper;
import com.gcc.hrms.mapper.EmployeeMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DepartmentService {

    private final DepartmentMapper departmentMapper;
    private final EmployeeMapper employeeMapper;

    public DepartmentService(DepartmentMapper departmentMapper, EmployeeMapper employeeMapper) {
        this.departmentMapper = departmentMapper;
        this.employeeMapper = employeeMapper;
    }

    public List<DepartmentView> list() {
        List<Department> departments = departmentMapper.selectList(
                Wrappers.<Department>lambdaQuery().orderByAsc(Department::getId));
        List<Employee> employees = employeeMapper.selectList(null);
        Map<Long, List<Employee>> byDepartment = employees.stream()
                .collect(Collectors.groupingBy(Employee::getDepartmentId));
        Map<Long, Employee> employeesById = employees.stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));

        return departments.stream().map(department -> {
            List<Employee> members = byDepartment.getOrDefault(department.getId(), List.of());
            BigDecimal total = members.stream()
                    .filter(employee -> "ACTIVE".equals(employee.getStatus()))
                    .map(Employee::getBaseSalary)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            Employee manager = department.getManagerEmployeeId() == null
                    ? null
                    : employeesById.get(department.getManagerEmployeeId());
            return new DepartmentView(
                    department.getId(),
                    department.getName(),
                    department.getManagerEmployeeId(),
                    manager == null ? null : manager.getName(),
                    department.getDescription(),
                    members.size(),
                    total,
                    Boolean.TRUE.equals(department.getAllowManagerSalaryView())
            );
        }).toList();
    }

    public DepartmentView create(DepartmentRequest request) {
        Department department = new Department();
        department.setName(request.name().trim());
        department.setManagerEmployeeId(request.managerEmployeeId());
        department.setDescription(request.description());
        department.setAllowManagerSalaryView(Boolean.TRUE.equals(request.allowManagerSalaryView()));
        departmentMapper.insert(department);
        return list().stream()
                .filter(view -> view.id().equals(department.getId()))
                .findFirst()
                .orElseThrow();
    }

    public DepartmentView update(Long id, DepartmentRequest request) {
        Department department = require(id);
        department.setName(request.name().trim());
        department.setManagerEmployeeId(request.managerEmployeeId());
        department.setDescription(request.description());
        department.setAllowManagerSalaryView(Boolean.TRUE.equals(request.allowManagerSalaryView()));
        departmentMapper.updateById(department);
        return list().stream()
                .filter(view -> view.id().equals(id))
                .findFirst()
                .orElseThrow();
    }

    public void delete(Long id) {
        require(id);
        Long count = employeeMapper.selectCount(
                Wrappers.<Employee>lambdaQuery().eq(Employee::getDepartmentId, id));
        if (count != null && count > 0) {
            throw new BusinessException("该部门还有 " + count + " 名员工，不能删除");
        }
        departmentMapper.deleteById(id);
    }

    public Department require(Long id) {
        Department department = departmentMapper.selectById(id);
        if (department == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "部门不存在");
        }
        return department;
    }
}
