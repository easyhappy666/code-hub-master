package com.codehub.controller;

import com.codehub.common.CurrentUser;
import com.codehub.common.Result;
import com.codehub.model.entity.BlogComment;
import com.codehub.service.BlogCommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 博客评论 Controller
 */
@RestController
@RequestMapping("/blog/comment")
public class BlogCommentController {

    @Autowired
    private BlogCommentService blogCommentService;

    /**
     * 获取文章评论列表
     */
    @GetMapping("/article/{articleId}")
    public Result<List<Map<String, Object>>> getArticleComments(
            @PathVariable Long articleId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return Result.success(blogCommentService.getArticleComments(articleId, page, size));
    }

    /**
     * 创建评论
     */
    @PostMapping
    public Result<BlogComment> createComment(
            @RequestBody BlogComment comment,
            @CurrentUser Map<String, Object> user) {
        Long userId = Long.valueOf(user.get("id").toString());
        return Result.success(blogCommentService.createComment(comment, userId));
    }

    /**
     * 删除评论
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteComment(
            @PathVariable Long id,
            @CurrentUser Map<String, Object> user) {
        Long userId = Long.valueOf(user.get("id").toString());
        blogCommentService.deleteComment(id, userId);
        return Result.success(null);
    }

    /**
     * 点赞评论
     */
    @PostMapping("/{id}/like")
    public Result<Void> likeComment(@PathVariable Long id) {
        blogCommentService.likeComment(id);
        return Result.success(null);
    }
}