package com.gcc.hrms.security;

import com.gcc.hrms.entity.SysUser;

public record LoginUser(Long id, String username, String displayName, String role, Long employeeId) {

    public static LoginUser from(SysUser user) {
        return new LoginUser(user.getId(), user.getUsername(), user.getDisplayName(), user.getRole(), user.getEmployeeId());
    }
}
