package com.codehub.controller;

import com.codehub.common.CurrentUser;
import com.codehub.common.Result;
import com.codehub.common.ResultCode;
import com.codehub.model.entity.SocialFollow;
import com.codehub.service.SocialFollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 用户关注 Controller
 */
@RestController
@RequestMapping("/social/follow")
public class SocialFollowController {

    @Autowired
    private SocialFollowService socialFollowService;

    private Long getUserId(Map<String, Object> currentUser) {
        if (currentUser == null || currentUser.get("id") == null) return null;
        return Long.valueOf(currentUser.get("id").toString());
    }

    /**
     * 关注用户
     */
    @PostMapping("/{userId}")
    public Result<Void> follow(
            @PathVariable Long userId,
            @CurrentUser Map<String, Object> currentUser) {
        Long currentUserId = getUserId(currentUser);
        if (currentUserId == null) return Result.error(ResultCode.UNAUTHORIZED);
        socialFollowService.follow(currentUserId, userId);
        return Result.success(null);
    }

    /**
     * 取消关注
     */
    @DeleteMapping("/{userId}")
    public Result<Void> unfollow(
            @PathVariable Long userId,
            @CurrentUser Map<String, Object> currentUser) {
        Long currentUserId = getUserId(currentUser);
        if (currentUserId == null) return Result.error(ResultCode.UNAUTHORIZED);
        socialFollowService.unfollow(currentUserId, userId);
        return Result.success(null);
    }

    /**
     * 检查是否已关注（未登录返回 false）
     */
    @GetMapping("/status/{userId}")
    public Result<Boolean> isFollowing(
            @PathVariable Long userId,
            @CurrentUser Map<String, Object> currentUser) {
        Long currentUserId = getUserId(currentUser);
        if (currentUserId == null) return Result.success(false);
        return Result.success(socialFollowService.isFollowing(currentUserId, userId));
    }

    /**
     * 获取关注列表
     */
    @GetMapping("/following/{userId}")
    public Result<List<Map<String, Object>>> getFollowingList(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return Result.success(socialFollowService.getFollowingList(userId, page, size));
    }

    /**
     * 获取粉丝列表
     */
    @GetMapping("/followers/{userId}")
    public Result<List<Map<String, Object>>> getFollowerList(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return Result.success(socialFollowService.getFollowerList(userId, page, size));
    }

    /**
     * 获取关注统计
     */
    @GetMapping("/stats/{userId}")
    public Result<Map<String, Long>> getFollowStats(@PathVariable Long userId) {
        return Result.success(socialFollowService.getFollowStats(userId));
    }
}