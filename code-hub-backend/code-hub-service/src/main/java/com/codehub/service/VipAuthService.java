package com.codehub.service;

/**
 * VIP权限服务接口
 */
public interface VipAuthService {

    /**
     * 检查用户是否有VIP权限
     */
    boolean hasVip(Long userId);

    /**
     * 检查用户是否是超级VIP（年度VIP）
     */
    boolean hasSuperVip(Long userId);

    /**
     * 检查用户是否可以提问（需要积分）
     */
    boolean canAsk(Long userId);

    /**
     * 检查用户是否可以悬赏
     */
    boolean canOfferBounty(Long userId, Integer bounty);

    /**
     * 检查用户是否可以邀请回答
     */
    boolean canInviteAnswer(Long userId);

    /**
     * 检查用户是否可以查看VIP专享内容
     */
    boolean canViewVipContent(Long userId);

    /**
     * 获取用户的VIP过期时间
     */
    java.time.LocalDateTime getVipExpireTime(Long userId);
}