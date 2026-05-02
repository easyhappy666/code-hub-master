package com.codehub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.codehub.model.entity.BlogTag;
import org.apache.ibatis.annotations.Mapper;

/**
 * 博客标签 Mapper 接口
 */
@Mapper
public interface BlogTagMapper extends BaseMapper<BlogTag> {
}