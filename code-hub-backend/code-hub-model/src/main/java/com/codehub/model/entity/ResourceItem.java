package com.codehub.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 资源条目实体类
 *
 * @author Code Hub Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("resource_item")
public class ResourceItem extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 资源ID
     */
    private Long id;

    /**
     * 资源类型: link-链接型, tutorial-教程型
     */
    private String type;

    /**
     * 教程型资源的Markdown内容
     */
    private String content;

    /**
     * 封面图URL
     */
    private String coverImage;

    /**
     * 分类ID
     */
    private Long categoryId;

    /**
     * 发布用户ID
     */
    private Long userId;

    /**
     * 资源标题
     */
    private String title;

    /**
     * 资源描述
     */
    private String description;

    /**
     * 资源链接
     */
    private String url;

    /**
     * 资源图标/图标emoji
     */
    private String icon;

    /**
     * 标签，逗号分隔
     */
    private String tags;

    /**
     * 收藏数
     */
    private Integer stars;

    /**
     * 浏览数
     */
    private Integer views;

    /**
     * 点赞数
     */
    private Integer likes;

    /**
     * 评论数
     */
    private Integer comments;

    /**
     * 状态：0-待审核，1-已发布，2-已拒绝
     */
    private Integer status;

    /**
     * 是否推荐：0-否，1-是
     */
    private Integer isRecommend;

    // 非数据库字段，用于返回作者信息
    @TableField(exist = false)
    private String userName;

    @TableField(exist = false)
    private String userAvatar;

    @TableField(exist = false)
    private String userBio;

    @TableField(exist = false)
    private String categoryName;
}
