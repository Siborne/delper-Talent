package com.gcc.hrms.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.gcc.hrms.common.BusinessException;
import com.gcc.hrms.dto.LoginRequest;
import com.gcc.hrms.dto.LoginResponse;
import com.gcc.hrms.entity.SysUser;
import com.gcc.hrms.mapper.SysUserMapper;
import com.gcc.hrms.security.JwtService;
import com.gcc.hrms.security.LoginUser;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class AuthService {

    private static final int MAX_FAILURES = 5;
    private static final Duration LOCK_DURATION = Duration.ofMinutes(10);

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final StringRedisTemplate redisTemplate;

    public AuthService(SysUserMapper userMapper,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       StringRedisTemplate redisTemplate) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.redisTemplate = redisTemplate;
    }

    public LoginResponse login(LoginRequest request) {
        String failureKey = "login:fail:" + request.username();
        String failures = redisTemplate.opsForValue().get(failureKey);
        if (failures != null && Integer.parseInt(failures) >= MAX_FAILURES) {
            throw new BusinessException(HttpStatus.TOO_MANY_REQUESTS, "登录失败次数过多，请 10 分钟后再试");
        }

        SysUser user = userMapper.selectOne(
                Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, request.username()));
        if (user == null || !"ACTIVE".equals(user.getStatus())
                || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            Long count = redisTemplate.opsForValue().increment(failureKey);
            redisTemplate.expire(failureKey, LOCK_DURATION);
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "账号或密码错误");
        }

        redisTemplate.delete(failureKey);
        LoginUser loginUser = LoginUser.from(user);
        return new LoginResponse(
                jwtService.issue(loginUser),
                user.getId(),
                user.getDisplayName(),
                user.getRole(),
                user.getEmployeeId()
        );
    }

    public void logout(String token) {
        if (token == null || token.isBlank()) {
            return;
        }
        redisTemplate.opsForValue().set("jwt:blacklist:" + token, "1", jwtService.ttl());
    }
}
