package com.codehub.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.codehub.model.entity.SocialFollow;

import java.util.List;
import java.util.Map;

/**
 * 用户关注 Service 接口
 */
public interface SocialFollowService extends IService<SocialFollow> {

    /**
     * 关注用户
     */
    void follow(Long userId, Long followUserId);

    /**
     * 取消关注
     */
    void unfollow(Long userId, Long followUserId);

    /**
     * 检查是否已关注
     */
    boolean isFollowing(Long userId, Long followUserId);

    /**
     * 获取用户关注列表
     */
    List<Map<String, Object>> getFollowingList(Long userId, Integer page, Integer size);

    /**
     * 获取用户粉丝列表
     */
    List<Map<String, Object>> getFollowerList(Long userId, Integer page, Integer size);

    /**
     * 获取关注数和粉丝数
     */
    Map<String, Long> getFollowStats(Long userId);
}