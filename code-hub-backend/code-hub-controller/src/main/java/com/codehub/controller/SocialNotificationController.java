package com.codehub.controller;

import com.codehub.common.CurrentUser;
import com.codehub.common.Result;
import com.codehub.common.ResultCode;
import com.codehub.model.entity.SocialNotification;
import com.codehub.service.SocialNotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 用户通知 Controller
 */
@RestController
@RequestMapping("/social/notification")
public class SocialNotificationController {

    @Autowired
    private SocialNotificationService socialNotificationService;

    /**
     * 从 currentUser 中安全获取 userId，未登录返回 null
     */
    private Long getUserId(Map<String, Object> currentUser) {
        if (currentUser == null || currentUser.get("id") == null) {
            return null;
        }
        return Long.valueOf(currentUser.get("id").toString());
    }

    /**
     * 获取通知列表
     */
    @GetMapping
    public Result<List<SocialNotification>> getNotificationList(
            @CurrentUser Map<String, Object> currentUser,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) Integer isRead) {
        Long userId = getUserId(currentUser);
        if (userId == null) return Result.error(ResultCode.UNAUTHORIZED);
        return Result.success(socialNotificationService.getNotificationList(userId, page, size, isRead));
    }

    /**
     * 标记已读
     */
    @PutMapping("/{id}/read")
    public Result<Void> markAsRead(
            @PathVariable Long id,
            @CurrentUser Map<String, Object> currentUser) {
        Long userId = getUserId(currentUser);
        if (userId == null) return Result.error(ResultCode.UNAUTHORIZED);
        socialNotificationService.markAsRead(id, userId);
        return Result.success(null);
    }

    /**
     * 标记全部已读
     */
    @PutMapping("/read-all")
    public Result<Void> markAllAsRead(@CurrentUser Map<String, Object> currentUser) {
        Long userId = getUserId(currentUser);
        if (userId == null) return Result.error(ResultCode.UNAUTHORIZED);
        socialNotificationService.markAllAsRead(userId);
        return Result.success(null);
    }

    /**
     * 获取未读数量（未登录返回 0）
     */
    @GetMapping("/unread-count")
    public Result<Long> getUnreadCount(@CurrentUser Map<String, Object> currentUser) {
        Long userId = getUserId(currentUser);
        if (userId == null) return Result.success(0L);
        return Result.success(socialNotificationService.getUnreadCount(userId));
    }

    /**
     * 删除通知
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteNotification(
            @PathVariable Long id,
            @CurrentUser Map<String, Object> currentUser) {
        Long userId = getUserId(currentUser);
        if (userId == null) return Result.error(ResultCode.UNAUTHORIZED);
        socialNotificationService.deleteNotification(id, userId);
        return Result.success(null);
    }
}