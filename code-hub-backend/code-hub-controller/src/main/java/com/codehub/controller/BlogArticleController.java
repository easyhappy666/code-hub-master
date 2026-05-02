package com.codehub.controller;

import com.codehub.common.CurrentUser;
import com.codehub.common.Result;
import com.codehub.model.entity.BlogArticle;
import com.codehub.service.BlogArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 博客文章 Controller
 */
@RestController
@RequestMapping("/blog/article")
public class BlogArticleController {

    @Autowired
    private BlogArticleService blogArticleService;

    /**
     * 获取文章列表
     */
    @GetMapping("/list")
    public Result<Map<String, Object>> getArticleList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        return Result.success(blogArticleService.getList(page, size, categoryId, tag, status, keyword));
    }

    /**
     * 获取推荐文章
     */
    @GetMapping("/recommend")
    public Result<List<BlogArticle>> getRecommendArticles(
            @RequestParam(defaultValue = "10") Integer limit) {
        return Result.success(blogArticleService.getRecommendList(limit));
    }

    /**
     * 获取文章详情
     */
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getArticleDetail(@PathVariable Long id) {
        return Result.success(blogArticleService.getArticleDetail(id));
    }

    /**
     * 创建文章
     */
    @PostMapping
    public Result<BlogArticle> createArticle(
            @RequestBody BlogArticle article,
            @CurrentUser Map<String, Object> user) {
        Long userId = Long.valueOf(user.get("id").toString());
        return Result.success(blogArticleService.createArticle(article, userId));
    }

    /**
     * 更新文章
     */
    @PutMapping("/{id}")
    public Result<BlogArticle> updateArticle(
            @PathVariable Long id,
            @RequestBody BlogArticle article,
            @CurrentUser Map<String, Object> user) {
        Long userId = Long.valueOf(user.get("id").toString());
        article.setId(id);
        return Result.success(blogArticleService.updateArticle(article, userId));
    }

    /**
     * 删除文章
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteArticle(
            @PathVariable Long id,
            @CurrentUser Map<String, Object> user) {
        Long userId = Long.valueOf(user.get("id").toString());
        blogArticleService.deleteArticle(id, userId);
        return Result.success(null);
    }

    /**
     * 获取用户文章列表
     */
    @GetMapping("/user/{userId}")
    public Result<List<BlogArticle>> getUserArticles(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(blogArticleService.getUserArticles(userId, page, size));
    }

    /**
     * 点赞/取消点赞文章
     */
    @PostMapping("/{id}/like")
    public Result<Map<String, Object>> likeArticle(
            @PathVariable Long id,
            @CurrentUser Map<String, Object> user) {
        if (user == null) {
            return Result.error(401, "请先登录");
        }
        Long userId = Long.valueOf(user.get("id").toString());
        return Result.success(blogArticleService.likeArticle(id, userId));
    }

    /**
     * 收藏/取消收藏文章
     */
    @PostMapping("/{id}/collect")
    public Result<Map<String, Object>> collectArticle(
            @PathVariable Long id,
            @CurrentUser Map<String, Object> user) {
        if (user == null) {
            return Result.error(401, "请先登录");
        }
        Long userId = Long.valueOf(user.get("id").toString());
        return Result.success(blogArticleService.collectArticle(id, userId));
    }

    /**
     * 检查用户是否点赞了文章
     */
    @GetMapping("/{id}/like/status")
    public Result<Boolean> checkLikeStatus(
            @PathVariable Long id,
            @CurrentUser Map<String, Object> user) {
        if (user == null) {
            return Result.success(false);
        }
        Long userId = Long.valueOf(user.get("id").toString());
        return Result.success(blogArticleService.checkLikeStatus(id, userId));
    }

    /**
     * 检查用户是否收藏了文章
     */
    @GetMapping("/{id}/collect/status")
    public Result<Boolean> checkCollectStatus(
            @PathVariable Long id,
            @CurrentUser Map<String, Object> user) {
        if (user == null) {
            return Result.success(false);
        }
        Long userId = Long.valueOf(user.get("id").toString());
        return Result.success(blogArticleService.checkCollectStatus(id, userId));
    }

    /**
     * 获取用户收藏的文章列表
     */
    @GetMapping("/collect")
    public Result<List<Map<String, Object>>> getMyCollectedArticles(
            @CurrentUser Map<String, Object> user) {
        if (user == null) {
            return Result.error(401, "请先登录");
        }
        Long userId = Long.valueOf(user.get("id").toString());
        return Result.success(blogArticleService.getUserCollectedArticles(userId));
    }
}