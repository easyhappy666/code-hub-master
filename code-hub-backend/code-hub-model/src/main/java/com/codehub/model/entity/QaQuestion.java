package com.codehub.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 问答问题实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("qa_question")
public class QaQuestion extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 提问用户ID */
    private Long userId;

    /** 分类ID */
    private Long categoryId;

    /** 问题标题 */
    private String title;

    /** 问题内容（Markdown） */
    private String content;

    /** 标签（逗号分隔） */
    private String tags;

    /** 悬赏积分 */
    private Integer bounty;

    /** 浏览数 */
    private Integer views;

    /** 回答数 */
    private Integer answerCount;

    /** 点赞数 */
    private Integer likes;

    /** 状态：0-关闭，1-开放，2-已解决 */
    private Integer status;

    /** 最佳答案ID */
    private Long bestAnswerId;

    /** 是否置顶：0-否，1-是 */
    private Integer isTop;

    /** 是否删除 */
    @TableField("deleted")
    private Integer deleted;
}
