package com.codehub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.codehub.common.BusinessException;
import com.codehub.common.Result;
import com.codehub.common.ResultCode;
import com.codehub.mapper.*;
import com.codehub.model.entity.*;
import com.codehub.service.ResourceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 资源服务实现类
 *
 * @author Code Hub Team
 */
@Slf4j
@Service
public class ResourceServiceImpl implements ResourceService {

    private final ResourceCategoryMapper categoryMapper;
    private final ResourceItemMapper resourceMapper;
    private final ResourceCollectMapper collectMapper;
    private final ResourceLikeMapper likeMapper;
    private final ResourceCommentMapper commentMapper;
    private final SysUserMapper userMapper;

    public ResourceServiceImpl(ResourceCategoryMapper categoryMapper,
                               ResourceItemMapper resourceMapper,
                               ResourceCollectMapper collectMapper,
                               ResourceLikeMapper likeMapper,
                               ResourceCommentMapper commentMapper,
                               SysUserMapper userMapper) {
        this.categoryMapper = categoryMapper;
        this.resourceMapper = resourceMapper;
        this.collectMapper = collectMapper;
        this.likeMapper = likeMapper;
        this.commentMapper = commentMapper;
        this.userMapper = userMapper;
    }

    // ==================== 分类管理 ====================

    @Override
    public Result<?> getAllCategories() {
        LambdaQueryWrapper<ResourceCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResourceCategory::getStatus, 1)
               .orderByAsc(ResourceCategory::getSort);
        List<ResourceCategory> categories = categoryMapper.selectList(wrapper);
        return Result.success(categories);
    }

    @Override
    public Result<?> getCategoryById(Long id) {
        ResourceCategory category = categoryMapper.selectById(id);
        if (category == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        return Result.success(category);
    }

    // ==================== 资源管理 ====================

    @Override
    public Result<?> getResourcePage(Long categoryId, String keyword, String sortBy, Integer pageNum, Integer pageSize) {
        Page<ResourceItem> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ResourceItem> wrapper = new LambdaQueryWrapper<>();
        
        // 状态过滤（只显示已发布的）
        wrapper.eq(ResourceItem::getStatus, 1);
        
        // 分类过滤
        if (categoryId != null && categoryId > 0) {
            wrapper.eq(ResourceItem::getCategoryId, categoryId);
        }
        
        // 关键词搜索
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(ResourceItem::getTitle, keyword)
                              .or()
                              .like(ResourceItem::getDescription, keyword));
        }
        
        // 排序
        if ("stars".equals(sortBy)) {
            wrapper.orderByDesc(ResourceItem::getStars);
        } else if ("hot".equals(sortBy)) {
            wrapper.orderByDesc(ResourceItem::getViews);
        } else {
            wrapper.orderByDesc(ResourceItem::getCreateTime);
        }
        
        Page<ResourceItem> result = resourceMapper.selectPage(page, wrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("pages", result.getPages());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());
        
        return Result.success(data);
    }

    @Override
    public Result<?> getResourceById(Long id) {
        // 增加浏览数
        incrementViews(id);
        
        ResourceItem resource = resourceMapper.selectById(id);
        if (resource == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        
        // 获取作者信息
        SysUser user = userMapper.selectById(resource.getUserId());
        if (user != null) {
            resource.setUserName(user.getNickname());
            resource.setUserAvatar(user.getAvatar());
            resource.setUserBio(user.getBio());
        }
        
        // 获取分类名称
        ResourceCategory category = categoryMapper.selectById(resource.getCategoryId());
        if (category != null) {
            resource.setCategoryName(category.getName());
        }
        
        return Result.success(resource);
    }

    @Override
    @Transactional
    public Result<?> createResource(ResourceItem resource, Long userId) {
        resource.setUserId(userId);
        resource.setStatus(0); // 待审核
        resource.setStars(0);
        resource.setViews(0);
        resource.setLikes(0);
        resource.setComments(0);
        resource.setIsRecommend(0);
        resource.setCreateTime(LocalDateTime.now());
        resource.setUpdateTime(LocalDateTime.now());
        
        resourceMapper.insert(resource);
        log.info("用户 {} 创建资源: {}", userId, resource.getTitle());
        
        return Result.success("资源提交成功，等待审核");
    }

    @Override
    @Transactional
    public Result<?> updateResource(ResourceItem resource, Long userId) {
        ResourceItem existing = resourceMapper.selectById(resource.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        
        // 检查是否是资源所有者
        if (!existing.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        
        resource.setUserId(existing.getUserId());
        resource.setStatus(existing.getStatus());
        resource.setUpdateTime(LocalDateTime.now());
        
        resourceMapper.updateById(resource);
        log.info("用户 {} 更新资源: {}", userId, resource.getId());
        
        return Result.success("资源更新成功");
    }

    @Override
    @Transactional
    public Result<?> deleteResource(Long id, Long userId) {
        ResourceItem existing = resourceMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        
        if (!existing.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN);
        }
        
        resourceMapper.deleteById(id);
        log.info("用户 {} 删除资源: {}", userId, id);
        
        return Result.success("删除成功");
    }

    // ==================== 收藏管理 ====================

    @Override
    @Transactional
    public Result<?> collectResource(Long resourceId, Long userId) {
        // 检查资源是否存在
        ResourceItem resource = resourceMapper.selectById(resourceId);
        if (resource == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        
        // 检查是否已收藏
        LambdaQueryWrapper<ResourceCollect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResourceCollect::getUserId, userId)
               .eq(ResourceCollect::getResourceId, resourceId);
        if (collectMapper.selectCount(wrapper) > 0) {
            throw new BusinessException(ResultCode.RESOURCE_COLLECTED);
        }
        
        // 创建收藏记录
        ResourceCollect collect = new ResourceCollect();
        collect.setUserId(userId);
        collect.setResourceId(resourceId);
        collect.setCreateTime(LocalDateTime.now());
        collectMapper.insert(collect);
        
        // 更新收藏数
        resource.setStars(resource.getStars() + 1);
        resourceMapper.updateById(resource);
        
        log.info("用户 {} 收藏资源 {}", userId, resourceId);
        
        // 返回更新后的收藏数和收藏状态
        Map<String, Object> data = new HashMap<>();
        data.put("stars", resource.getStars());
        data.put("collected", true);
        return Result.success("收藏成功", data);
    }

    @Override
    @Transactional
    public Result<?> uncollectResource(Long resourceId, Long userId) {
        LambdaQueryWrapper<ResourceCollect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResourceCollect::getUserId, userId)
               .eq(ResourceCollect::getResourceId, resourceId);
        ResourceCollect collect = collectMapper.selectOne(wrapper);
        
        if (collect == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_COLLECTED);
        }
        
        collectMapper.deleteById(collect.getId());
        
        // 更新收藏数
        ResourceItem resource = resourceMapper.selectById(resourceId);
        Integer newStars = null;
        if (resource != null && resource.getStars() > 0) {
            resource.setStars(resource.getStars() - 1);
            resourceMapper.updateById(resource);
            newStars = resource.getStars();
        }
        
        log.info("用户 {} 取消收藏资源 {}", userId, resourceId);
        
        // 返回更新后的收藏数和收藏状态
        Map<String, Object> data = new HashMap<>();
        data.put("stars", newStars != null ? newStars : 0);
        data.put("collected", false);
        return Result.success("已取消收藏", data);
    }

    @Override
    public Result<?> getUserResources(Long userId, Integer pageNum, Integer pageSize) {
        Page<ResourceItem> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ResourceItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResourceItem::getUserId, userId)
               .orderByDesc(ResourceItem::getCreateTime);
        
        Page<ResourceItem> result = resourceMapper.selectPage(page, wrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        
        return Result.success(data);
    }

    // ==================== 收藏管理 ====================

    @Override
    public Result<?> getUserCollections(Long userId, Integer pageNum, Integer pageSize) {
        Page<ResourceCollect> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ResourceCollect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResourceCollect::getUserId, userId)
               .orderByDesc(ResourceCollect::getCreateTime);
        
        Page<ResourceCollect> result = collectMapper.selectPage(page, wrapper);
        
        // 联表查询资源详情
        List<Map<String, Object>> collectionDetails = new java.util.ArrayList<>();
        for (ResourceCollect collect : result.getRecords()) {
            ResourceItem resource = resourceMapper.selectById(collect.getResourceId());
            if (resource != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", resource.getId());
                item.put("title", resource.getTitle());
                item.put("description", resource.getDescription());
                item.put("url", resource.getUrl());
                item.put("categoryId", resource.getCategoryId());
                item.put("stars", resource.getStars());
                item.put("likes", resource.getLikes());
                item.put("views", resource.getViews());
                item.put("collectTime", collect.getCreateTime());
                
                // 获取分类名称
                ResourceCategory category = categoryMapper.selectById(resource.getCategoryId());
                if (category != null) {
                    item.put("categoryName", category.getName());
                }
                
                collectionDetails.add(item);
            }
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("records", collectionDetails);
        data.put("total", result.getTotal());
        
        return Result.success(data);
    }

    // ==================== 点赞管理 ====================

    @Override
    @Transactional
    public Result<?> likeResource(Long resourceId, Long userId) {
        ResourceItem resource = resourceMapper.selectById(resourceId);
        if (resource == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }
        
        // 检查是否已点赞
        LambdaQueryWrapper<ResourceLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResourceLike::getUserId, userId)
               .eq(ResourceLike::getResourceId, resourceId);
        if (likeMapper.selectCount(wrapper) > 0) {
            return unlikeResource(resourceId, userId);
        }
        
        // 创建点赞记录
        ResourceLike like = new ResourceLike();
        like.setUserId(userId);
        like.setResourceId(resourceId);
        like.setCreateTime(LocalDateTime.now());
        likeMapper.insert(like);
        
        // 更新点赞数
        resource.setLikes(resource.getLikes() + 1);
        resourceMapper.updateById(resource);
        
        // 返回更新后的点赞数和点赞状态
        Map<String, Object> data = new HashMap<>();
        data.put("likes", resource.getLikes());
        data.put("liked", true);
        return Result.success("点赞成功", data);
    }

    @Override
    @Transactional
    public Result<?> unlikeResource(Long resourceId, Long userId) {
        LambdaQueryWrapper<ResourceLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResourceLike::getUserId, userId)
               .eq(ResourceLike::getResourceId, resourceId);
        ResourceLike like = likeMapper.selectOne(wrapper);
        
        Integer newLikes = null;
        if (like != null) {
            likeMapper.deleteById(like.getId());
            
            ResourceItem resource = resourceMapper.selectById(resourceId);
            if (resource != null && resource.getLikes() > 0) {
                resource.setLikes(resource.getLikes() - 1);
                resourceMapper.updateById(resource);
                newLikes = resource.getLikes();
            }
        }
        
        // 返回更新后的点赞数和点赞状态
        Map<String, Object> data = new HashMap<>();
        data.put("likes", newLikes != null ? newLikes : 0);
        data.put("liked", false);
        return Result.success("已取消点赞", data);
    }

    // ==================== 评论管理 ====================

    @Override
    public Result<?> getResourceComments(Long resourceId, Integer pageNum, Integer pageSize) {
        Page<ResourceComment> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ResourceComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResourceComment::getResourceId, resourceId)
               .eq(ResourceComment::getStatus, 1)
               .eq(ResourceComment::getParentId, 0L)
               .orderByDesc(ResourceComment::getCreateTime);

        Page<ResourceComment> result = commentMapper.selectPage(page, wrapper);

        List<Map<String, Object>> commentList = new java.util.ArrayList<>();
        for (ResourceComment comment : result.getRecords()) {
            Map<String, Object> item = buildCommentMap(comment);
            // 查询子评论
            List<ResourceComment> children = commentMapper.selectList(
                    new LambdaQueryWrapper<ResourceComment>()
                            .eq(ResourceComment::getParentId, comment.getId())
                            .eq(ResourceComment::getStatus, 1)
                            .orderByAsc(ResourceComment::getCreateTime));
            List<Map<String, Object>> childrenList = new java.util.ArrayList<>();
            for (ResourceComment child : children) {
                childrenList.add(buildCommentMap(child));
            }
            item.put("children", childrenList);
            commentList.add(item);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("records", commentList);
        data.put("total", result.getTotal());
        return Result.success(data);
    }

    @Override
    @Transactional
    public Result<?> addComment(Long resourceId, Long userId, String content, Long parentId) {
        ResourceItem resource = resourceMapper.selectById(resourceId);
        if (resource == null) {
            throw new BusinessException(ResultCode.RESOURCE_NOT_FOUND);
        }

        ResourceComment comment = new ResourceComment();
        comment.setResourceId(resourceId);
        comment.setUserId(userId);
        comment.setContent(content);
        comment.setParentId(parentId != null ? parentId : 0L);
        comment.setLikes(0);
        comment.setStatus(1);
        commentMapper.insert(comment);

        // 查询用户信息，返回完整评论信息
        Map<String, Object> data = buildCommentMap(comment);
        data.put("children", new java.util.ArrayList<>());

        return Result.success("评论成功", data);
    }

    @Override
    @Transactional
    public Result<?> deleteComment(Long commentId, Long userId) {
        ResourceComment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            return Result.error("评论不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            return Result.error(ResultCode.FORBIDDEN);
        }
        // 软删除
        comment.setStatus(0);
        commentMapper.updateById(comment);
        return Result.success("删除成功");
    }


    // ==================== 浏览记录 ====================

    /**
     * 构建评论 Map（含用户信息）
     */
    private Map<String, Object> buildCommentMap(ResourceComment comment) {
        Map<String, Object> item = new HashMap<>();
        item.put("id", comment.getId());
        item.put("content", comment.getContent());
        item.put("createTime", comment.getCreateTime());
        item.put("likes", comment.getLikes());
        item.put("userId", comment.getUserId());
        item.put("parentId", comment.getParentId());
        SysUser user = userMapper.selectById(comment.getUserId());
        if (user != null) {
            item.put("author", user.getNickname() != null ? user.getNickname() : user.getUsername());
            item.put("avatar", user.getAvatar());
        } else {
            item.put("author", "用户");
            item.put("avatar", "");
        }
        return item;
    }

    @Async
    @Override
    public void incrementViews(Long resourceId) {
        ResourceItem resource = resourceMapper.selectById(resourceId);
        if (resource != null) {
            resource.setViews(resource.getViews() + 1);
            resourceMapper.updateById(resource);
        }
    }
}
