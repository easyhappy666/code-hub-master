package com.codehub.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户通知实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("social_notification")
public class SocialNotification extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 通知ID
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 通知用户ID
     */
    private Long userId;

    /**
     * 通知类型：like-点赞，comment-评论，follow-关注，system-系统
     */
    private String type;

    /**
     * 通知标题
     */
    private String title;

    /**
     * 通知内容
     */
    private String content;

    /**
     * 来源用户ID
     */
    private Long sourceUserId;

    /**
     * 来源ID（文章ID、评论ID等）
     */
    private Long sourceId;

    /**
     * 是否已读：0-否，1-是
     */
    private Integer isRead;
}