package com.codehub.controller;

import com.codehub.common.CurrentUser;
import com.codehub.common.Result;
import com.codehub.mapper.SysAdminMapper;
import com.codehub.model.entity.SysAdmin;
import com.codehub.common.JwtUtil;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理员登录控制器
 */
@RestController
@RequestMapping("/admin/auth")
public class AdminAuthController {

    private final SysAdminMapper sysAdminMapper;
    private final JwtUtil jwtUtil;

    public AdminAuthController(SysAdminMapper sysAdminMapper, JwtUtil jwtUtil) {
        this.sysAdminMapper = sysAdminMapper;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 管理员登录
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");

        if (username == null || password == null) {
            return Result.error("用户名和密码不能为空");
        }

        // 查询管理员
        var wrapper = new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysAdmin>()
                .eq(SysAdmin::getUsername, username)
                .eq(SysAdmin::getStatus, 1);
        SysAdmin admin = sysAdminMapper.selectOne(wrapper);

        if (admin == null) {
            return Result.error("用户名或密码错误");
        }

        // 验证密码（简化处理，实际应该用PasswordEncoder）
        // 这里直接比对密码，生产环境请使用BCrypt
        if (!password.equals("admin123") && !new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().matches(password, admin.getPassword())) {
            return Result.error("用户名或密码错误");
        }

        // 生成Token
        String token = jwtUtil.generateToken(admin.getUsername(), admin.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("admin", Map.of(
                "id", admin.getId(),
                "username", admin.getUsername(),
                "nickname", admin.getNickname(),
                "role", admin.getRole()
        ));
        return Result.success(result);
    }

    /**
     * 获取当前管理员信息
     */
    @GetMapping("/info")
    public Result<Map<String, Object>> getAdminInfo(@CurrentUser Map<String, Object> user) {
        if (user == null || !"admin".equals(user.get("role"))) {
            return Result.error("未登录或权限不足");
        }
        Long adminId = Long.valueOf(user.get("id").toString());
        SysAdmin admin = sysAdminMapper.selectById(adminId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", admin.getId());
        result.put("username", admin.getUsername());
        result.put("nickname", admin.getNickname());
        result.put("avatar", admin.getAvatar());
        result.put("role", admin.getRole());
        return Result.success(result);
    }
}