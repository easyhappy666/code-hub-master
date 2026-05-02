package com.codehub.service;

import com.codehub.common.Result;

/**
 * 认证服务接口
 *
 * @author Code Hub Team
 */
public interface AuthService {

    /**
     * 用户注册
     */
    Result<?> register(String username, String password, String email);

    /**
     * 用户登录
     */
    Result<?> login(String username, String password);

    /**
     * 获取当前用户信息
     */
    Result<?> getCurrentUser();

    /**
     * 退出登录
     */
    Result<?> logout();
}
