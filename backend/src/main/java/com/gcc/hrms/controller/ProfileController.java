package com.gcc.hrms.controller;

import com.gcc.hrms.common.ApiResponse;
import com.gcc.hrms.common.BusinessException;
import com.gcc.hrms.dto.EmployeeView;
import com.gcc.hrms.entity.Employee;
import com.gcc.hrms.mapper.EmployeeMapper;
import com.gcc.hrms.security.CurrentUser;
import com.gcc.hrms.security.LoginUser;
import com.gcc.hrms.service.EmployeeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    private final EmployeeMapper employeeMapper;
    private final EmployeeService employeeService;

    public ProfileController(EmployeeMapper employeeMapper, EmployeeService employeeService) {
        this.employeeMapper = employeeMapper;
        this.employeeService = employeeService;
    }

    @GetMapping
    public ApiResponse<EmployeeView> profile() {
        LoginUser user = CurrentUser.get();
        if (user.employeeId() == null) {
            throw new BusinessException("当前账号未关联员工");
        }
        return ApiResponse.ok(employeeService.get(user.employeeId(), user));
    }

    @PutMapping
    public ApiResponse<EmployeeView> update(@RequestBody Map<String, String> body) {
        LoginUser user = CurrentUser.get();
        if (user.employeeId() == null) {
            throw new BusinessException("当前账号未关联员工");
        }
        Employee employee = employeeService.require(user.employeeId());
        employee.setPhone(body.get("phone"));
        employee.setEmail(body.get("email"));
        employeeMapper.updateById(employee);
        return ApiResponse.ok(employeeService.get(employee.getId(), user));
    }
}
