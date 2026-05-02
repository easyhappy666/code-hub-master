package com.codehub.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 内容举报实体类
 */
@Data
@TableName("report")
public class Report {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 举报人ID
     */
    private Long reporterId;

    /**
     * 目标类型:question,answer,article,comment,user
     */
    private String targetType;

    /**
     * 目标ID
     */
    private Long targetId;

    /**
     * 举报原因
     */
    private String reason;

    /**
     * 详细说明
     */
    private String description;

    /**
     * 状态:0-待处理,1-已处理,2-已驳回
     */
    private Integer status;

    /**
     * 处理人ID
     */
    private Long handlerId;

    /**
     * 处理结果
     */
    private String handleResult;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    /**
     * 处理时间
     */
    private LocalDateTime handledAt;
}