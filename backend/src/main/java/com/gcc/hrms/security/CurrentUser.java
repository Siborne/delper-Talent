package com.gcc.hrms.security;

import com.gcc.hrms.common.BusinessException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class CurrentUser {

    private CurrentUser() {
    }

    public static LoginUser get() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser user)) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "请先登录");
        }
        return user;
    }

    public static boolean hasRole(String... roles) {
        String role = get().role();
        for (String allowed : roles) {
            if (allowed.equals(role)) {
                return true;
            }
        }
        return false;
    }

    public static void requireRole(String... roles) {
        if (!hasRole(roles)) {
            throw new BusinessException(HttpStatus.FORBIDDEN, "没有执行该操作的权限");
        }
    }
}
