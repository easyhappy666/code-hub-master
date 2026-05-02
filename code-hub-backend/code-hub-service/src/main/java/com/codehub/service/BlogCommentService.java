package com.codehub.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.codehub.model.entity.BlogComment;

import java.util.List;
import java.util.Map;

/**
 * 博客评论 Service 接口
 */
public interface BlogCommentService extends IService<BlogComment> {

    /**
     * 获取文章评论列表
     */
    List<Map<String, Object>> getArticleComments(Long articleId, Integer page, Integer size);

    /**
     * 创建评论
     */
    BlogComment createComment(BlogComment comment, Long userId);

    /**
     * 删除评论
     */
    void deleteComment(Long id, Long userId);

    /**
     * 点赞评论
     */
    void likeComment(Long id);
}