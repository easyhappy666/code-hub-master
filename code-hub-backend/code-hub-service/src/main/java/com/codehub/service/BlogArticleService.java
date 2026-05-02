package com.codehub.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.codehub.model.entity.BlogArticle;

import java.util.List;
import java.util.Map;

/**
 * 博客文章 Service 接口
 */
public interface BlogArticleService extends IService<BlogArticle> {

    /**
     * 获取文章列表（分页），返回包含 records（带 author）和 total 的 Map
     */
    Map<String, Object> getList(Integer page, Integer size, Long categoryId, String tag, Integer status, String keyword);

    /**
     * 获取推荐文章
     */
    List<BlogArticle> getRecommendList(Integer limit);

    /**
     * 获取文章详情
     */
    Map<String, Object> getArticleDetail(Long id);

    /**
     * 创建文章
     */
    BlogArticle createArticle(BlogArticle article, Long userId);

    /**
     * 更新文章
     */
    BlogArticle updateArticle(BlogArticle article, Long userId);

    /**
     * 删除文章
     */
    void deleteArticle(Long id, Long userId);

    /**
     * 获取用户文章列表
     */
    List<BlogArticle> getUserArticles(Long userId, Integer page, Integer size);

    /**
     * 点赞/取消点赞文章
     */
    Map<String, Object> likeArticle(Long articleId, Long userId);

    /**
     * 收藏/取消收藏文章
     */
    Map<String, Object> collectArticle(Long articleId, Long userId);

    /**
     * 检查用户是否点赞了文章
     */
    boolean checkLikeStatus(Long articleId, Long userId);

    /**
     * 检查用户是否收藏了文章
     */
    boolean checkCollectStatus(Long articleId, Long userId);

    /**
     * 获取用户收藏的文章列表
     */
    List<Map<String, Object>> getUserCollectedArticles(Long userId);
}