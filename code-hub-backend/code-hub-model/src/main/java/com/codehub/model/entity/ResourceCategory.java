package com.codehub.model.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 资源分类实体类
 *
 * @author Code Hub Team
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("resource_category")
public class ResourceCategory extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 分类ID
     */
    private Long id;

    /**
     * 分类名称
     */
    private String name;

    /**
     * 分类图标
     */
    private String icon;

    /**
     * 分类颜色
     */
    private String color;

    /**
     * 显示顺序
     */
    private Integer sort;

    /**
     * 状态：0-禁用，1-正常
     */
    private Integer status;
}
