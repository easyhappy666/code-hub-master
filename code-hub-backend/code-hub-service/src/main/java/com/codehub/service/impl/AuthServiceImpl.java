package com.codehub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.codehub.common.*;
import com.codehub.mapper.SysUserMapper;
import com.codehub.model.entity.SysUser;
import com.codehub.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 认证服务实现类
 *
 * @author Code Hub Team
 */
@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(SysUserMapper userMapper, 
                          PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public Result<?> register(String username, String password, String email) {
        log.info("尝试注册用户: {}", username);
        
        try {
            // 检查用户名是否存在
            LambdaQueryWrapper<SysUser> usernameWrapper = new LambdaQueryWrapper<>();
            usernameWrapper.eq(SysUser::getUsername, username);
            long count = userMapper.selectCount(usernameWrapper);
            log.info("用户名检查结果: {}", count);
            
            if (count > 0) {
                return Result.error(ResultCode.USERNAME_EXIST.getCode(), "用户名已存在");
            }

            // 检查邮箱是否存在
            LambdaQueryWrapper<SysUser> emailWrapper = new LambdaQueryWrapper<>();
            emailWrapper.eq(SysUser::getEmail, email);
            if (userMapper.selectCount(emailWrapper) > 0) {
                return Result.error(ResultCode.EMAIL_EXIST.getCode(), "邮箱已被使用");
            }

            // 创建用户
            SysUser user = new SysUser();
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(password));
            user.setEmail(email);
            user.setNickname(username);
            user.setStatus(1);
            user.setIsVip(0);
            user.setScore(0);
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());

            userMapper.insert(user);
            log.info("用户 {} 注册成功", username);

            return Result.success("注册成功");
        } catch (Exception e) {
            log.error("注册失败: {}", e.getMessage());
            return Result.error(500, "注册失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> login(String username, String password) {
        log.info("尝试登录用户: {}", username);
        
        try {
            // 查询用户
            LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(SysUser::getUsername, username);
            SysUser user = userMapper.selectOne(wrapper);

            log.info("查询到的用户: {}", user != null ? user.getUsername() : "null");
            
            if (user == null) {
                return Result.error(ResultCode.USER_NOT_FOUND.getCode(), "用户不存在");
            }

            // 检查用户状态
            if (user.getStatus() == 0) {
                return Result.error(ResultCode.USER_DISABLED.getCode(), "用户已被禁用");
            }

            // 验证密码
            boolean matches = passwordEncoder.matches(password, user.getPassword());
            log.info("密码验证结果: {}", matches);

            if (!matches) {
                return Result.error(ResultCode.INVALID_CREDENTIALS.getCode(), "密码错误");
            }

            // 生成 Token
            String token = jwtUtil.generateToken(user.getUsername(), user.getId());

            // 更新最后登录信息
            user.setLastLoginTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            userMapper.updateById(user);

            log.info("用户 {} 登录成功", username);

            // 返回用户信息和 Token
            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("userInfo", Map.of(
                "id", user.getId(),
                "username", user.getUsername(),
                "nickname", user.getNickname(),
                "email", user.getEmail(),
                "avatar", user.getAvatar() != null ? user.getAvatar() : "",
                "isVip", user.getIsVip()
            ));

            return Result.success("登录成功", data);
        } catch (Exception e) {
            log.error("登录失败: {}", e.getMessage());
            return Result.error(500, "登录失败: " + e.getMessage());
        }
    }

    @Override
    public Result<?> getCurrentUser() {
        // 获取当前用户信息逻辑
        return Result.success();
    }

    @Override
    public Result<?> logout() {
        return Result.success("退出成功");
    }
}