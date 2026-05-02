package com.codehub.controller;

import com.codehub.common.CurrentUser;
import com.codehub.common.Result;
import com.codehub.model.entity.SysUser;
import com.codehub.model.entity.VipPackage;
import com.codehub.mapper.SysUserMapper;
import com.codehub.service.ScoreService;
import com.codehub.service.VipAuthService;
import com.codehub.service.VipPackageService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户VIP控制器
 */
@RestController
@RequestMapping("/user/vip")
public class UserVipController {

    private final SysUserMapper sysUserMapper;
    private final VipPackageService vipPackageService;
    private final VipAuthService vipAuthService;
    private final ScoreService scoreService;

    public UserVipController(SysUserMapper sysUserMapper, VipPackageService vipPackageService,
                             VipAuthService vipAuthService, ScoreService scoreService) {
        this.sysUserMapper = sysUserMapper;
        this.vipPackageService = vipPackageService;
        this.vipAuthService = vipAuthService;
        this.scoreService = scoreService;
    }

    /**
     * 获取当前用户VIP状态
     */
    @GetMapping("/status")
    public Result<Map<String, Object>> getVipStatus(@CurrentUser Map<String, Object> user) {
        if (user == null) return Result.error("请先登录");
        Long userId = Long.valueOf(user.get("id").toString());
        SysUser sysUser = sysUserMapper.selectById(userId);
        
        Map<String, Object> result = new HashMap<>();
        boolean isVip = vipAuthService.hasVip(userId);
        result.put("isVip", isVip);
        result.put("isSuperVip", vipAuthService.hasSuperVip(userId));
        result.put("expireTime", sysUser.getVipExpireTime());
        
        // 如果是VIP，计算剩余天数
        if (isVip && sysUser.getVipExpireTime() != null) {
            long days = java.time.Duration.between(LocalDateTime.now(), sysUser.getVipExpireTime()).toDays();
            result.put("remainingDays", Math.max(0, days));
        } else {
            result.put("remainingDays", 0);
        }
        
        return Result.success(result);
    }

    /**
     * 开通/续费VIP
     */
    @PostMapping("/purchase")
    public Result<Map<String, Object>> purchaseVip(
            @CurrentUser Map<String, Object> user,
            @RequestParam Long packageId) {
        if (user == null) return Result.error("请先登录");
        Long userId = Long.valueOf(user.get("id").toString());
        
        // 获取套餐信息
        VipPackage pkg = vipPackageService.getPackageById(packageId);
        if (pkg == null || pkg.getStatus() != 1) {
            return Result.error("套餐不存在或已下架");
        }
        
        // TODO: 这里需要调用支付接口，实际项目中应该集成支付宝/微信支付
        // 当前简化处理：模拟支付成功，直接开通VIP
        
        SysUser sysUser = sysUserMapper.selectById(userId);
        LocalDateTime now = LocalDateTime.now();
        
        // 计算新的过期时间
        LocalDateTime newExpireTime;
        if (sysUser.getVipExpireTime() != null && sysUser.getVipExpireTime().isAfter(now)) {
            // 续费：从当前过期时间开始计算
            newExpireTime = sysUser.getVipExpireTime().plusDays(pkg.getDurationDays());
        } else {
            // 新购：从当前时间开始计算
            newExpireTime = now.plusDays(pkg.getDurationDays());
        }
        
        sysUser.setIsVip(1);
        sysUser.setVipExpireTime(newExpireTime);
        sysUserMapper.updateById(sysUser);
        
        // 记录积分消费（如果需要）
        // scoreService.consumeScore(userId, pkg.getPrice().intValue(), "购买VIP", "vip", packageId);
        
        Map<String, Object> result = new HashMap<>();
        result.put("message", "VIP开通成功！");
        result.put("expireTime", newExpireTime);
        return Result.success(result);
    }
}