package com.codehub.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.codehub.common.Result;
import com.codehub.model.entity.ResourceCategory;
import com.codehub.model.entity.ResourceItem;

import java.util.Map;

/**
 * 资源服务接口
 *
 * @author Code Hub Team
 */
public interface ResourceService {

    // ==================== 分类管理 ====================

    /**
     * 获取所有分类
     */
    Result<?> getAllCategories();

    /**
     * 获取分类详情
     */
    Result<?> getCategoryById(Long id);

    // ==================== 资源管理 ====================

    /**
     * 分页获取资源列表
     */
    Result<?> getResourcePage(Long categoryId, String keyword, String sortBy, Integer pageNum, Integer pageSize);

    /**
     * 获取资源详情
     */
    Result<?> getResourceById(Long id);

    /**
     * 创建资源
     */
    Result<?> createResource(ResourceItem resource, Long userId);

    /**
     * 更新资源
     */
    Result<?> updateResource(ResourceItem resource, Long userId);

    /**
     * 删除资源
     */
    Result<?> deleteResource(Long id, Long userId);

    /**
     * 获取用户发布的资源列表
     */
    Result<?> getUserResources(Long userId, Integer pageNum, Integer pageSize);

    // ==================== 收藏管理 ====================

    /**
     * 收藏资源
     */
    Result<?> collectResource(Long resourceId, Long userId);

    /**
     * 取消收藏
     */
    Result<?> uncollectResource(Long resourceId, Long userId);

    /**
     * 获取用户收藏列表
     */
    Result<?> getUserCollections(Long userId, Integer pageNum, Integer pageSize);

    // ==================== 点赞管理 ====================

    /**
     * 点赞资源
     */
    Result<?> likeResource(Long resourceId, Long userId);

    /**
     * 取消点赞
     */
    Result<?> unlikeResource(Long resourceId, Long userId);

    // ==================== 评论管理 ====================

    /**
     * 获取资源评论列表
     */
    Result<?> getResourceComments(Long resourceId, Integer pageNum, Integer pageSize);

    /**
     * 发表评论
     */
    Result<?> addComment(Long resourceId, Long userId, String content, Long parentId);

    /**
     * 删除评论
     */
    Result<?> deleteComment(Long commentId, Long userId);

    // ==================== 浏览记录 ====================

    /**
     * 增加浏览数
     */
    void incrementViews(Long resourceId);
}
