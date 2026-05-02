package com.codehub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.codehub.model.entity.BlogComment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 博客评论 Mapper 接口
 */
@Mapper
public interface BlogCommentMapper extends BaseMapper<BlogComment> {
}