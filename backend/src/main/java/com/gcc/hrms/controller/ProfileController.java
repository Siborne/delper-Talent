package com.gcc.hrms.controller;

import com.gcc.hrms.common.ApiResponse;
import com.gcc.hrms.common.BusinessException;
import com.gcc.hrms.dto.EmployeeView;
import com.gcc.hrms.dto.ProfileView;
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
    public ApiResponse<ProfileView> profile() {
        LoginUser user = CurrentUser.get();
        return ApiResponse.ok(toProfile(user));
    }

    @PutMapping
    public ApiResponse<ProfileView> update(@RequestBody Map<String, String> body) {
        LoginUser user = CurrentUser.get();
        if (user.employeeId() == null) {
            throw new BusinessException("当前账号未关联员工，无法修改联系方式");
        }
        Employee employee = employeeService.require(user.employeeId());
        if (body.containsKey("phone")) {
            employee.setPhone(body.get("phone"));
        }
        if (body.containsKey("email")) {
            employee.setEmail(body.get("email"));
        }
        if (body.containsKey("avatarUrl")) {
            employee.setAvatarUrl(body.get("avatarUrl"));
        }
        employeeMapper.updateById(employee);
        return ApiResponse.ok(toProfile(user));
    }

    private ProfileView toProfile(LoginUser user) {
        EmployeeView employee = user.employeeId() == null
                ? null
                : employeeService.get(user.employeeId(), user);
        return new ProfileView(user.id(), user.username(), user.displayName(), user.role(), employee);
    }
}
