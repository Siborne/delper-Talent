package com.gcc.hrms.controller;

import com.gcc.hrms.common.ApiResponse;
import com.gcc.hrms.dto.RaiseRequest;
import com.gcc.hrms.dto.RaiseReviewRequest;
import com.gcc.hrms.dto.RaiseView;
import com.gcc.hrms.security.CurrentUser;
import com.gcc.hrms.service.RaiseService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/raises")
public class RaiseController {

    private final RaiseService raiseService;

    public RaiseController(RaiseService raiseService) {
        this.raiseService = raiseService;
    }

    @GetMapping
    public ApiResponse<List<RaiseView>> list() {
        return ApiResponse.ok(raiseService.list(CurrentUser.get()));
    }

    @PostMapping
    public ApiResponse<RaiseView> submit(@Valid @RequestBody RaiseRequest request) {
        return ApiResponse.ok(raiseService.submit(request, CurrentUser.get()));
    }

    @PostMapping("/{id}/review")
    public ApiResponse<RaiseView> review(@PathVariable Long id,
                                         @Valid @RequestBody RaiseReviewRequest request) {
        return ApiResponse.ok(raiseService.review(id, request, CurrentUser.get()));
    }

    @PostMapping("/{id}/revoke")
    public ApiResponse<RaiseView> revoke(@PathVariable Long id) {
        return ApiResponse.ok(raiseService.revoke(id, CurrentUser.get()));
    }

    @PostMapping("/{id}/send-back")
    public ApiResponse<RaiseView> sendBack(@PathVariable Long id) {
        return ApiResponse.ok(raiseService.sendBack(id, CurrentUser.get()));
    }
}
