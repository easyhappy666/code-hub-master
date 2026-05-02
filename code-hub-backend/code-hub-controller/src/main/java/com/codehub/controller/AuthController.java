package com.codehub.controller;

import com.codehub.common.CurrentUser;
import com.codehub.common.Result;
import com.codehub.model.entity.SysUser;
import com.codehub.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

/**
 * 认证控制器
 *
 * @author Code Hub Team
 */
@Slf4j
@RestController
@RequestMapping("/auth")
@Tag(name = "认证管理", description = "用户注册、登录相关接口")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "用户注册", description = "注册新用户账号")
    public Result<?> register(@RequestBody Map<String, String> registerRequest) {
        String username = registerRequest.get("username");
        String password = registerRequest.get("password");
        String email = registerRequest.get("email");
        return authService.register(username, password, email);
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录", description = "用户名密码登录")
    public Result<?> login(@RequestBody Map<String, String> loginRequest) {
        String username = loginRequest.get("username");
        String password = loginRequest.get("password");
        return authService.login(username, password);
    }

    @PostMapping("/logout")
    @Operation(summary = "退出登录", description = "退出当前登录状态")
    public Result<?> logout() {
        return authService.logout();
    }

    @GetMapping("/currentUser")
    @Operation(summary = "获取当前用户", description = "获取当前登录用户信息")
    public Result<?> getCurrentUser(@CurrentUser SysUser user) {
        if (user == null) {
            return Result.error(401, "请先登录");
        }
        return Result.success(user);
    }
}
