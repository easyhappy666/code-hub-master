package com.codehub.controller;

import com.codehub.common.Result;
import com.codehub.mapper.SysUserMapper;
import com.codehub.model.entity.SysUser;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 管理后台 - 用户管理
 */
@RestController
@RequestMapping("/admin/user")
public class AdminUserController {

    private final SysUserMapper sysUserMapper;

    public AdminUserController(SysUserMapper sysUserMapper) {
        this.sysUserMapper = sysUserMapper;
    }

    /**
     * 用户列表
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getUserList(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        
        Page<SysUser> p = new Page<>(page, size);
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w
                    .like(SysUser::getUsername, keyword)
                    .or()
                    .like(SysUser::getNickname, keyword)
                    .or()
                    .like(SysUser::getEmail, keyword));
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }
        wrapper.orderByDesc(SysUser::getId);
        
        Page<SysUser> result = sysUserMapper.selectPage(p, wrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", result.getRecords());
        data.put("total", result.getTotal());
        data.put("page", result.getCurrent());
        data.put("size", result.getSize());
        
        return Result.success(data);
    }

    /**
     * 用户详情
     */
    @GetMapping("/{id}")
    public Result<SysUser> getUserDetail(@PathVariable Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user != null) {
            user.setPassword(null); // 不返回密码
        }
        return Result.success(user);
    }

    /**
     * 禁用/启用用户
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setStatus(status);
        sysUserMapper.updateById(user);
        return Result.success(null);
    }

    /**
     * 修改用户VIP
     */
    @PutMapping("/{id}/vip")
    public Result<Void> updateUserVip(@PathVariable Long id, @RequestParam Integer isVip) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setIsVip(isVip);
        sysUserMapper.updateById(user);
        return Result.success(null);
    }

    /**
     * 重置用户积分
     */
    @PutMapping("/{id}/score")
    public Result<Void> resetUserScore(@PathVariable Long id, @RequestParam Integer score) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setScore(score);
        sysUserMapper.updateById(user);
        return Result.success(null);
    }

    /**
     * 删除用户（软删除）
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        // 软删除：设置为禁用状态
        SysUser user = new SysUser();
        user.setId(id);
        user.setStatus(0);
        sysUserMapper.updateById(user);
        return Result.success(null);
    }
}