package com.codehub.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 资源评论实体类
 *
 * @author Code Hub Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("resource_comment")
public class ResourceComment extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 评论ID
     */
    private Long id;

    /**
     * 资源ID
     */
    private Long resourceId;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 父评论ID（0为顶层评论）
     */
    private Long parentId;

    /**
     * 评论内容
     */
    private String content;

    /**
     * 点赞数
     */
    private Integer likes;

    /**
     * 状态：0-删除，1-正常
     */
    private Integer status;
}
