package com.codehub.service.impl;

import com.codehub.mapper.SysUserMapper;
import com.codehub.model.entity.SysUser;
import com.codehub.service.VipAuthService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * VIP权限服务实现类
 */
@Service
public class VipAuthServiceImpl implements VipAuthService {

    private static final int ASK_COST_SCORE = 50; // 提问消耗积分
    private static final int MIN_BOUNTY_SCORE = 10; // 悬赏最低积分

    private final SysUserMapper sysUserMapper;

    public VipAuthServiceImpl(SysUserMapper sysUserMapper) {
        this.sysUserMapper = sysUserMapper;
    }

    @Override
    public boolean hasVip(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) return false;
        if (user.getIsVip() == null || user.getIsVip() != 1) return false;
        // 检查VIP是否过期
        if (user.getVipExpireTime() == null) return false;
        return user.getVipExpireTime().isAfter(LocalDateTime.now());
    }

    @Override
    public boolean hasSuperVip(Long userId) {
        // 超级VIP：年度VIP（365天）
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) return false;
        if (user.getIsVip() != 1 || user.getVipExpireTime() == null) return false;
        // 检查是否过期且有效期>=365天
        if (!user.getVipExpireTime().isAfter(LocalDateTime.now())) return false;
        // TODO: 需要记录购买的是哪个套餐，目前简化为检查是否在有效期内
        return true;
    }

    @Override
    public boolean canAsk(Long userId) {
        // 提问需要一定积分
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) return false;
        int score = user.getScore() != null ? user.getScore() : 0;
        return score >= ASK_COST_SCORE;
    }

    @Override
    public boolean canOfferBounty(Long userId, Integer bounty) {
        if (bounty == null || bounty < MIN_BOUNTY_SCORE) return false;
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) return false;
        int score = user.getScore() != null ? user.getScore() : 0;
        return score >= bounty;
    }

    @Override
    public boolean canInviteAnswer(Long userId) {
        // 邀请回答需要VIP
        return hasVip(userId);
    }

    @Override
    public boolean canViewVipContent(Long userId) {
        // 查看VIP专享内容需要VIP
        return hasVip(userId);
    }

    @Override
    public LocalDateTime getVipExpireTime(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) return null;
        return user.getVipExpireTime();
    }
}