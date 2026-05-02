package com.codehub.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 积分记录实体类
 */
@Data
@TableName("score_record")
public class ScoreRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 类型:1-获得,2-消费
     */
    private Integer type;

    /**
     * 积分数量
     */
    private Integer score;

    /**
     * 原因
     */
    private String reason;

    /**
     * 关联类型
     */
    private String refType;

    /**
     * 关联ID
     */
    private Long refId;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}