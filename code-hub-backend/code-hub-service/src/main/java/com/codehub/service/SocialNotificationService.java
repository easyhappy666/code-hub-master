package com.codehub.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.codehub.model.entity.SocialNotification;

import java.util.List;
import java.util.Map;

/**
 * 用户通知 Service 接口
 */
public interface SocialNotificationService extends IService<SocialNotification> {

    /**
     * 获取用户通知列表
     */
    List<SocialNotification> getNotificationList(Long userId, Integer page, Integer size, Integer isRead);

    /**
     * 创建通知
     */
    void createNotification(SocialNotification notification);

    /**
     * 标记已读
     */
    void markAsRead(Long id, Long userId);

    /**
     * 标记全部已读
     */
    void markAllAsRead(Long userId);

    /**
     * 获取未读数量
     */
    long getUnreadCount(Long userId);

    /**
     * 删除通知
     */
    void deleteNotification(Long id, Long userId);
}