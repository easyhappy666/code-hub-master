package com.codehub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.codehub.model.entity.BlogLike;
import org.apache.ibatis.annotations.Mapper;

/**
 * 博客点赞 Mapper 接口
 */
@Mapper
public interface BlogLikeMapper extends BaseMapper<BlogLike> {
}
