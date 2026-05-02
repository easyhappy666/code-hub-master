package com.codehub.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 问答评论实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("qa_comment")
public class QaComment extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 回答ID */
    private Long answerId;

    /** 问题ID */
    private Long questionId;

    /** 评论用户ID */
    private Long userId;

    /** 父评论ID */
    private Long parentId;

    /** 评论内容 */
    private String content;

    /** 点赞数 */
    private Integer likes;

    /** 状态：0-删除，1-正常 */
    private Integer status;
}
