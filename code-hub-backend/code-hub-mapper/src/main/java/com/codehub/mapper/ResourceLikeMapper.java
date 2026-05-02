package com.codehub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.codehub.model.entity.ResourceLike;
import org.apache.ibatis.annotations.Mapper;

/**
 * 资源点赞 Mapper 接口
 *
 * @author Code Hub Team
 */
@Mapper
public interface ResourceLikeMapper extends BaseMapper<ResourceLike> {
}
