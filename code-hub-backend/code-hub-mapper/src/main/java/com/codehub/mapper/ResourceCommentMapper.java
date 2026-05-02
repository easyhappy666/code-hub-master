package com.codehub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.codehub.model.entity.ResourceComment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 资源评论 Mapper 接口
 *
 * @author Code Hub Team
 */
@Mapper
public interface ResourceCommentMapper extends BaseMapper<ResourceComment> {
}
