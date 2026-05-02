package com.codehub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.codehub.model.entity.BlogCategory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 博客分类 Mapper 接口
 */
@Mapper
public interface BlogCategoryMapper extends BaseMapper<BlogCategory> {
}