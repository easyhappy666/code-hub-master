package com.codehub.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 问答回答实体类
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("qa_answer")
public class QaAnswer extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 问题ID */
    private Long questionId;

    /** 回答用户ID */
    private Long userId;

    /** 回答内容（Markdown） */
    private String content;

    /** 点赞数 */
    private Integer likes;

    /** 是否最佳答案：0-否，1-是 */
    private Integer isBest;

    /** 状态：0-删除，1-正常 */
    private Integer status;
}
