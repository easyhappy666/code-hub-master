package com.codehub.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.codehub.common.CurrentUser;
import com.codehub.common.Result;
import com.codehub.mapper.ResourceCollectMapper;
import com.codehub.mapper.ResourceLikeMapper;
import com.codehub.model.entity.ResourceCollect;
import com.codehub.model.entity.ResourceLike;
import com.codehub.model.entity.ResourceItem;
import com.codehub.model.entity.SysUser;
import com.codehub.service.ResourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 资源控制器
 *
 * @author Code Hub Team
 */
@Slf4j
@RestController
@RequestMapping("/resource")
@Tag(name = "资源管理", description = "资源导航相关接口")
public class ResourceController {

    private final ResourceService resourceService;
    private final ResourceLikeMapper likeMapper;
    private final ResourceCollectMapper collectMapper;

    public ResourceController(ResourceService resourceService,
                              ResourceLikeMapper likeMapper,
                              ResourceCollectMapper collectMapper) {
        this.resourceService = resourceService;
        this.likeMapper = likeMapper;
        this.collectMapper = collectMapper;
    }

    // ==================== 分类管理 ====================

    @GetMapping("/category")
    @Operation(summary = "获取所有分类", description = "获取资源分类列表")
    public Result<?> getAllCategories() {
        return resourceService.getAllCategories();
    }

    @GetMapping("/category/{id}")
    @Operation(summary = "获取分类详情", description = "根据ID获取分类信息")
    public Result<?> getCategoryById(
            @Parameter(description = "分类ID") @PathVariable Long id) {
        return resourceService.getCategoryById(id);
    }

    // ==================== 资源管理 ====================

    @GetMapping
    @Operation(summary = "获取资源列表", description = "分页获取资源列表，支持分类和关键词筛选")
    public Result<?> getResourcePage(
            @Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "排序方式") @RequestParam(defaultValue = "latest") String sortBy,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "12") Integer pageSize) {
        return resourceService.getResourcePage(categoryId, keyword, sortBy, pageNum, pageSize);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取资源详情", description = "根据ID获取资源详情，同时增加浏览数")
    public Result<?> getResourceById(
            @Parameter(description = "资源ID") @PathVariable Long id) {
        return resourceService.getResourceById(id);
    }

    @PostMapping
    @Operation(summary = "创建资源", description = "提交新资源，需要登录")
    public Result<?> createResource(
            @RequestBody ResourceItem resource,
            @CurrentUser SysUser user) {
        return resourceService.createResource(resource, user.getId());
    }

    @PutMapping
    @Operation(summary = "更新资源", description = "更新资源信息，只能更新自己的资源")
    public Result<?> updateResource(
            @RequestBody ResourceItem resource,
            @CurrentUser SysUser user) {
        return resourceService.updateResource(resource, user.getId());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除资源", description = "删除资源，只能删除自己的资源")
    public Result<?> deleteResource(
            @Parameter(description = "资源ID") @PathVariable Long id,
            @CurrentUser SysUser user) {
        return resourceService.deleteResource(id, user.getId());
    }

    @GetMapping("/my")
    @Operation(summary = "获取我的资源", description = "获取当前用户发布的资源列表")
    public Result<?> getMyResources(
            @CurrentUser SysUser user,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "12") Integer pageSize) {
        return resourceService.getUserResources(user.getId(), pageNum, pageSize);
    }

    /**
     * 获取指定用户的资源列表（公开接口）
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户资源列表", description = "获取指定用户发布的资源列表")
    public Result<?> getUserResources(
            @Parameter(description = "用户ID") @PathVariable Long userId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer pageSize) {
        return resourceService.getUserResources(userId, pageNum, pageSize);
    }

    // ==================== 收藏管理 ====================

    @PostMapping("/{id}/collect")
    @Operation(summary = "收藏资源", description = "收藏指定资源")
    public Result<?> collectResource(
            @Parameter(description = "资源ID") @PathVariable Long id,
            @CurrentUser SysUser user) {
        return resourceService.collectResource(id, user.getId());
    }

    @DeleteMapping("/{id}/collect")
    @Operation(summary = "取消收藏", description = "取消收藏指定资源")
    public Result<?> uncollectResource(
            @Parameter(description = "资源ID") @PathVariable Long id,
            @CurrentUser SysUser user) {
        return resourceService.uncollectResource(id, user.getId());
    }

    @GetMapping("/collect")
    @Operation(summary = "获取收藏列表", description = "获取当前用户的收藏列表")
    public Result<?> getUserCollections(
            @CurrentUser SysUser user,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "12") Integer pageSize) {
        return resourceService.getUserCollections(user.getId(), pageNum, pageSize);
    }

    // ==================== 点赞管理 ====================

    @PostMapping("/{id}/like")
    @Operation(summary = "点赞资源", description = "点赞指定资源，已点赞则取消")
    public Result<?> likeResource(
            @Parameter(description = "资源ID") @PathVariable Long id,
            @CurrentUser SysUser user) {
        return resourceService.likeResource(id, user.getId());
    }

    @DeleteMapping("/{id}/like")
    @Operation(summary = "取消点赞", description = "取消点赞指定资源")
    public Result<?> unlikeResource(
            @Parameter(description = "资源ID") @PathVariable Long id,
            @CurrentUser SysUser user) {
        return resourceService.unlikeResource(id, user.getId());
    }

    @GetMapping("/{id}/like/status")
    @Operation(summary = "检查点赞状态", description = "检查当前用户是否点赞过该资源")
    public Result<?> checkLikeStatus(
            @Parameter(description = "资源ID") @PathVariable Long id,
            @CurrentUser SysUser user) {
        LambdaQueryWrapper<ResourceLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResourceLike::getUserId, user.getId())
               .eq(ResourceLike::getResourceId, id);
        boolean liked = likeMapper.selectCount(wrapper) > 0;
        return Result.success(liked);
    }

    @GetMapping("/{id}/collect/status")
    @Operation(summary = "检查收藏状态", description = "检查当前用户是否收藏过该资源")
    public Result<?> checkCollectStatus(
            @Parameter(description = "资源ID") @PathVariable Long id,
            @CurrentUser SysUser user) {
        LambdaQueryWrapper<ResourceCollect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ResourceCollect::getUserId, user.getId())
               .eq(ResourceCollect::getResourceId, id);
        boolean collected = collectMapper.selectCount(wrapper) > 0;
        return Result.success(collected);
    }

    // ==================== 评论管理 ====================

    @GetMapping("/{id}/comment")
    @Operation(summary = "获取资源评论", description = "分页获取资源评论列表")
    public Result<?> getComments(
            @Parameter(description = "资源ID") @PathVariable Long id,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页数量") @RequestParam(defaultValue = "20") Integer pageSize) {
        return resourceService.getResourceComments(id, pageNum, pageSize);
    }

    @PostMapping("/{id}/comment")
    @Operation(summary = "发表评论", description = "对资源发表评论，需要登录")
    public Result<?> addComment(
            @Parameter(description = "资源ID") @PathVariable Long id,
            @RequestBody java.util.Map<String, Object> body,
            @CurrentUser SysUser user) {
        String content = (String) body.get("content");
        if (content == null || content.trim().isEmpty()) {
            return Result.error("评论内容不能为空");
        }
        Long parentId = body.get("parentId") != null ? ((Number) body.get("parentId")).longValue() : 0L;
        return resourceService.addComment(id, user.getId(), content.trim(), parentId);
    }

    @DeleteMapping("/comment/{commentId}")
    @Operation(summary = "删除评论", description = "删除自己的评论")
    public Result<?> deleteComment(
            @Parameter(description = "评论ID") @PathVariable Long commentId,
            @CurrentUser SysUser user) {
        return resourceService.deleteComment(commentId, user.getId());
    }
}
