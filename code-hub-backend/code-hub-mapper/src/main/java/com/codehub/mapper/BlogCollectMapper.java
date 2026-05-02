package com.codehub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.codehub.model.entity.BlogCollect;
import org.apache.ibatis.annotations.Mapper;

/**
 * 博客收藏 Mapper 接口
 */
@Mapper
public interface BlogCollectMapper extends BaseMapper<BlogCollect> {
}
