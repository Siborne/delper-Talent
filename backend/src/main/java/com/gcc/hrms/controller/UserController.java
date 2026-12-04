package com.gcc.hrms.controller;

import com.gcc.hrms.common.ApiResponse;
import com.gcc.hrms.dto.UserRequest;
import com.gcc.hrms.dto.UserView;
import com.gcc.hrms.security.CurrentUser;
import com.gcc.hrms.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ApiResponse<List<UserView>> list() {
        CurrentUser.requireRole("ADMIN");
        return ApiResponse.ok(userService.list());
    }

    @PostMapping
    public ApiResponse<UserView> create(@Valid @RequestBody UserRequest request) {
        CurrentUser.requireRole("ADMIN");
        return ApiResponse.ok(userService.create(request));
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> update(@PathVariable Long id, @Valid @RequestBody UserRequest request) {
        CurrentUser.requireRole("ADMIN");
        userService.update(id, request);
        return ApiResponse.ok();
    }

    @PutMapping("/{id}/status")
    public ApiResponse<Void> toggleStatus(@PathVariable Long id, @RequestParam boolean enabled) {
        CurrentUser.requireRole("ADMIN");
        userService.toggleStatus(id, enabled);
        return ApiResponse.ok();
    }
}
