package com.codehub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.codehub.common.BusinessException;
import com.codehub.common.ResultCode;
import com.codehub.mapper.SocialNotificationMapper;
import com.codehub.model.entity.SocialNotification;
import com.codehub.service.SocialNotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户通知 Service 实现类
 */
@Service
public class SocialNotificationServiceImpl extends ServiceImpl<SocialNotificationMapper, SocialNotification> implements SocialNotificationService {

    @Override
    public List<SocialNotification> getNotificationList(Long userId, Integer page, Integer size, Integer isRead) {
        LambdaQueryWrapper<SocialNotification> wrapper = new LambdaQueryWrapper<SocialNotification>()
                .eq(SocialNotification::getUserId, userId)
                .orderByDesc(SocialNotification::getCreateTime);

        if (isRead != null) {
            wrapper.eq(SocialNotification::getIsRead, isRead);
        }

        return page(new Page<>(page, size), wrapper).getRecords();
    }

    @Override
    @Transactional
    public void createNotification(SocialNotification notification) {
        save(notification);
    }

    @Override
    @Transactional
    public void markAsRead(Long id, Long userId) {
        SocialNotification notification = getById(id);
        if (notification == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "通知不存在");
        }
        if (!notification.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权限操作");
        }

        notification.setIsRead(1);
        updateById(notification);
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<SocialNotification>()
                .eq(SocialNotification::getUserId, userId)
                .eq(SocialNotification::getIsRead, 0)
                .set(SocialNotification::getIsRead, 1));
    }

    @Override
    public long getUnreadCount(Long userId) {
        return count(new LambdaQueryWrapper<SocialNotification>()
                .eq(SocialNotification::getUserId, userId)
                .eq(SocialNotification::getIsRead, 0));
    }

    @Override
    @Transactional
    public void deleteNotification(Long id, Long userId) {
        SocialNotification notification = getById(id);
        if (notification == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "通知不存在");
        }
        if (!notification.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权限操作");
        }

        removeById(id);
    }
}