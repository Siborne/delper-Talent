package com.gcc.hrms.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gcc.hrms.common.BusinessException;
import com.gcc.hrms.dto.UserRequest;
import com.gcc.hrms.dto.UserView;
import com.gcc.hrms.entity.Employee;
import com.gcc.hrms.entity.SysUser;
import com.gcc.hrms.mapper.EmployeeMapper;
import com.gcc.hrms.mapper.SysUserMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class UserService {

    private static final Set<String> ROLES = Set.of("ADMIN", "HR", "MANAGER", "EMPLOYEE");

    private final SysUserMapper userMapper;
    private final EmployeeMapper employeeMapper;
    private final PasswordEncoder passwordEncoder;

    public UserService(SysUserMapper userMapper, EmployeeMapper employeeMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.employeeMapper = employeeMapper;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserView> list() {
        List<SysUser> users = userMapper.selectList(
                new LambdaQueryWrapper<SysUser>().orderByAsc(SysUser::getId));
        Map<Long, Employee> employees = employeeMapper.selectList(null).stream()
                .collect(Collectors.toMap(Employee::getId, Function.identity()));
        return users.stream().map(user -> {
            Employee employee = user.getEmployeeId() == null ? null : employees.get(user.getEmployeeId());
            return new UserView(
                    user.getId(),
                    user.getUsername(),
                    user.getDisplayName(),
                    user.getRole(),
                    user.getEmployeeId(),
                    employee == null ? null : employee.getName(),
                    user.getStatus()
            );
        }).toList();
    }

    @Transactional
    public UserView create(UserRequest request) {
        if (!ROLES.contains(request.role())) {
            throw new BusinessException("角色不正确");
        }
        if (!StringUtils.hasText(request.password())) {
            throw new BusinessException("请输入密码");
        }
        Long existing = userMapper.selectCount(
                new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, request.username()));
        if (existing != null && existing > 0) {
            throw new BusinessException("账号已存在");
        }
        if (request.employeeId() != null) {
            Long linked = userMapper.selectCount(
                    new LambdaQueryWrapper<SysUser>().eq(SysUser::getEmployeeId, request.employeeId()));
            if (linked != null && linked > 0) {
                throw new BusinessException("该员工已绑定账号");
            }
        }
        SysUser user = new SysUser();
        user.setUsername(request.username().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setDisplayName(request.displayName().trim());
        user.setRole(request.role());
        user.setEmployeeId(request.employeeId());
        user.setStatus("ACTIVE");
        userMapper.insert(user);
        return list().stream().filter(view -> view.id().equals(user.getId())).findFirst().orElseThrow();
    }

    @Transactional
    public void update(Long id, UserRequest request) {
        SysUser user = require(id);
        if (!ROLES.contains(request.role())) {
            throw new BusinessException("角色不正确");
        }
        user.setDisplayName(request.displayName().trim());
        user.setRole(request.role());
        user.setEmployeeId(request.employeeId());
        if (StringUtils.hasText(request.password())) {
            user.setPasswordHash(passwordEncoder.encode(request.password()));
        }
        userMapper.updateById(user);
    }

    @Transactional
    public void toggleStatus(Long id, boolean enabled) {
        SysUser user = require(id);
        if ("admin".equals(user.getUsername()) && !enabled) {
            throw new BusinessException("不能停用管理员账号");
        }
        user.setStatus(enabled ? "ACTIVE" : "DISABLED");
        userMapper.updateById(user);
    }

    public SysUser require(Long id) {
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(HttpStatus.NOT_FOUND, "账号不存在");
        }
        return user;
    }
}
