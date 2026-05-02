package com.codehub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.codehub.model.entity.BlogArticle;
import org.apache.ibatis.annotations.Mapper;

/**
 * 博客文章 Mapper 接口
 */
@Mapper
public interface BlogArticleMapper extends BaseMapper<BlogArticle> {
}