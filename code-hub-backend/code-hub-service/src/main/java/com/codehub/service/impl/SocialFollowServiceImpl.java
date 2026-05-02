package com.codehub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.codehub.common.BusinessException;
import com.codehub.common.ResultCode;
import com.codehub.mapper.SysUserMapper;
import com.codehub.mapper.SocialFollowMapper;
import com.codehub.model.entity.SysUser;
import com.codehub.model.entity.SocialFollow;
import com.codehub.service.SocialFollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 用户关注 Service 实现类
 */
@Service
public class SocialFollowServiceImpl extends ServiceImpl<SocialFollowMapper, SocialFollow> implements SocialFollowService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    @Transactional
    public void follow(Long userId, Long followUserId) {
        if (userId.equals(followUserId)) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "不能关注自己");
        }

        // 检查目标用户是否存在
        SysUser targetUser = sysUserMapper.selectById(followUserId);
        if (targetUser == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }

        // 检查是否已关注
        long count = count(new LambdaQueryWrapper<SocialFollow>()
                .eq(SocialFollow::getUserId, userId)
                .eq(SocialFollow::getFollowUserId, followUserId));

        if (count > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "已经关注了该用户");
        }

        // 创建关注关系
        SocialFollow follow = new SocialFollow();
        follow.setUserId(userId);
        follow.setFollowUserId(followUserId);
        save(follow);
    }

    @Override
    @Transactional
    public void unfollow(Long userId, Long followUserId) {
        remove(new LambdaQueryWrapper<SocialFollow>()
                .eq(SocialFollow::getUserId, userId)
                .eq(SocialFollow::getFollowUserId, followUserId));
    }

    @Override
    public boolean isFollowing(Long userId, Long followUserId) {
        long count = count(new LambdaQueryWrapper<SocialFollow>()
                .eq(SocialFollow::getUserId, userId)
                .eq(SocialFollow::getFollowUserId, followUserId));
        return count > 0;
    }

    @Override
    public List<Map<String, Object>> getFollowingList(Long userId, Integer page, Integer size) {
        List<SocialFollow> follows = page(new Page<>(page, size),
                new LambdaQueryWrapper<SocialFollow>()
                        .eq(SocialFollow::getUserId, userId)
                        .orderByDesc(SocialFollow::getCreateTime))
                .getRecords();

        List<Map<String, Object>> result = new ArrayList<>();
        for (SocialFollow follow : follows) {
            SysUser user = sysUserMapper.selectById(follow.getFollowUserId());
            if (user != null) {
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("id", user.getId());
                userInfo.put("username", user.getUsername());
                userInfo.put("nickname", user.getNickname());
                userInfo.put("avatar", user.getAvatar());
                userInfo.put("bio", user.getBio());
                userInfo.put("followTime", follow.getCreateTime());
                result.add(userInfo);
            }
        }

        return result;
    }

    @Override
    public List<Map<String, Object>> getFollowerList(Long userId, Integer page, Integer size) {
        List<SocialFollow> follows = page(new Page<>(page, size),
                new LambdaQueryWrapper<SocialFollow>()
                        .eq(SocialFollow::getFollowUserId, userId)
                        .orderByDesc(SocialFollow::getCreateTime))
                .getRecords();

        List<Map<String, Object>> result = new ArrayList<>();
        for (SocialFollow follow : follows) {
            SysUser user = sysUserMapper.selectById(follow.getUserId());
            if (user != null) {
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("id", user.getId());
                userInfo.put("username", user.getUsername());
                userInfo.put("nickname", user.getNickname());
                userInfo.put("avatar", user.getAvatar());
                userInfo.put("bio", user.getBio());
                userInfo.put("followTime", follow.getCreateTime());
                result.add(userInfo);
            }
        }

        return result;
    }

    @Override
    public Map<String, Long> getFollowStats(Long userId) {
        // 关注数
        long followingCount = count(new LambdaQueryWrapper<SocialFollow>()
                .eq(SocialFollow::getUserId, userId));

        // 粉丝数
        long followerCount = count(new LambdaQueryWrapper<SocialFollow>()
                .eq(SocialFollow::getFollowUserId, userId));

        Map<String, Long> stats = new HashMap<>();
        stats.put("following", followingCount);
        stats.put("followers", followerCount);

        return stats;
    }
}