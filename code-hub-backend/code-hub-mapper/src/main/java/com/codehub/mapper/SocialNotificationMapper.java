package com.codehub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.codehub.model.entity.SocialNotification;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户通知 Mapper 接口
 */
@Mapper
public interface SocialNotificationMapper extends BaseMapper<SocialNotification> {
}