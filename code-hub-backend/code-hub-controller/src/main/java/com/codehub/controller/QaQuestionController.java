package com.codehub.controller;

import com.codehub.common.CurrentUser;
import com.codehub.common.Result;
import com.codehub.model.entity.QaQuestion;
import com.codehub.service.QaQuestionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 问答问题 Controller
 */
@RestController
@RequestMapping("/qa/question")
@Tag(name = "问答社区-问题", description = "问题发布、查询、管理接口")
public class QaQuestionController {

    @Autowired
    private QaQuestionService qaQuestionService;

    /**
     * 获取问题列表
     */
    @GetMapping("/list")
    @Operation(summary = "获取问题列表")
    public Result<Map<String, Object>> getQuestionList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "latest") String sort) {
        return Result.success(qaQuestionService.getQuestionList(page, size, categoryId, tag, status, keyword, sort));
    }

    /**
     * 获取问题详情
     */
    @GetMapping("/{id}")
    @Operation(summary = "获取问题详情")
    public Result<Map<String, Object>> getQuestionDetail(@PathVariable Long id) {
        qaQuestionService.incrementViews(id);
        return Result.success(qaQuestionService.getQuestionDetail(id));
    }

    /**
     * 发布问题
     */
    @PostMapping
    @Operation(summary = "发布问题")
    public Result<QaQuestion> createQuestion(
            @RequestBody QaQuestion question,
            @CurrentUser Map<String, Object> user) {
        Long userId = Long.valueOf(user.get("id").toString());
        return Result.success(qaQuestionService.createQuestion(question, userId));
    }

    /**
     * 更新问题
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新问题")
    public Result<QaQuestion> updateQuestion(
            @PathVariable Long id,
            @RequestBody QaQuestion question,
            @CurrentUser Map<String, Object> user) {
        Long userId = Long.valueOf(user.get("id").toString());
        question.setId(id);
        return Result.success(qaQuestionService.updateQuestion(question, userId));
    }

    /**
     * 删除问题
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除问题")
    public Result<Void> deleteQuestion(
            @PathVariable Long id,
            @CurrentUser Map<String, Object> user) {
        Long userId = Long.valueOf(user.get("id").toString());
        qaQuestionService.deleteQuestion(id, userId);
        return Result.success(null);
    }

    /**
     * 关闭问题
     */
    @PostMapping("/{id}/close")
    @Operation(summary = "关闭问题")
    public Result<Void> closeQuestion(
            @PathVariable Long id,
            @CurrentUser Map<String, Object> user) {
        Long userId = Long.valueOf(user.get("id").toString());
        qaQuestionService.closeQuestion(id, userId);
        return Result.success(null);
    }

    /**
     * 获取用户的问题列表
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户问题列表")
    public Result<List<QaQuestion>> getUserQuestions(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(qaQuestionService.getUserQuestions(userId, page, size));
    }

    /**
     * 点赞/取消点赞问题
     */
    @PostMapping("/{id}/like")
    @Operation(summary = "点赞/取消点赞问题")
    public Result<Map<String, Object>> likeQuestion(
            @PathVariable Long id,
            @CurrentUser Map<String, Object> user) {
        if (user == null) {
            return Result.error(401, "请先登录");
        }
        Long userId = Long.valueOf(user.get("id").toString());
        return Result.success(qaQuestionService.likeQuestion(id, userId));
    }

    /**
     * 检查用户是否点赞了问题
     */
    @GetMapping("/{id}/like/status")
    @Operation(summary = "检查点赞状态")
    public Result<Boolean> checkLikeStatus(
            @PathVariable Long id,
            @CurrentUser Map<String, Object> user) {
        if (user == null) {
            return Result.success(false);
        }
        Long userId = Long.valueOf(user.get("id").toString());
        return Result.success(qaQuestionService.checkQuestionLikeStatus(id, userId));
    }
}
