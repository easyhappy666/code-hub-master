package com.codehub.controller;

import com.codehub.common.CurrentUser;
import com.codehub.common.Result;
import com.codehub.model.entity.QaAnswer;
import com.codehub.service.QaAnswerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 问答回答 Controller
 */
@RestController
@RequestMapping("/qa/answer")
@Tag(name = "问答社区-回答", description = "回答相关接口")
public class QaAnswerController {

    @Autowired
    private QaAnswerService qaAnswerService;

    /**
     * 获取问题的所有回答
     */
    @GetMapping("/question/{questionId}")
    @Operation(summary = "获取问题回答列表")
    public Result<List<Map<String, Object>>> getAnswersByQuestion(
            @PathVariable Long questionId,
            @CurrentUser Map<String, Object> user) {
        Long currentUserId = user != null ? Long.valueOf(user.get("id").toString()) : null;
        return Result.success(qaAnswerService.getAnswersByQuestion(questionId, currentUserId));
    }

    /**
     * 提交回答
     */
    @PostMapping
    @Operation(summary = "提交回答")
    public Result<QaAnswer> createAnswer(
            @RequestBody QaAnswer answer,
            @CurrentUser Map<String, Object> user) {
        Long userId = Long.valueOf(user.get("id").toString());
        return Result.success(qaAnswerService.createAnswer(answer, userId));
    }

    /**
     * 更新回答
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新回答")
    public Result<QaAnswer> updateAnswer(
            @PathVariable Long id,
            @RequestBody QaAnswer answer,
            @CurrentUser Map<String, Object> user) {
        Long userId = Long.valueOf(user.get("id").toString());
        answer.setId(id);
        return Result.success(qaAnswerService.updateAnswer(answer, userId));
    }

    /**
     * 删除回答
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除回答")
    public Result<Void> deleteAnswer(
            @PathVariable Long id,
            @CurrentUser Map<String, Object> user) {
        Long userId = Long.valueOf(user.get("id").toString());
        qaAnswerService.deleteAnswer(id, userId);
        return Result.success(null);
    }

    /**
     * 采纳最佳答案
     */
    @PostMapping("/accept")
    @Operation(summary = "采纳最佳答案")
    public Result<Void> acceptBestAnswer(
            @RequestParam Long questionId,
            @RequestParam Long answerId,
            @CurrentUser Map<String, Object> user) {
        Long userId = Long.valueOf(user.get("id").toString());
        qaAnswerService.acceptBestAnswer(questionId, answerId, userId);
        return Result.success(null);
    }

    /**
     * 点赞回答
     */
    @PostMapping("/{id}/like")
    @Operation(summary = "点赞回答")
    public Result<Void> likeAnswer(
            @PathVariable Long id,
            @CurrentUser Map<String, Object> user) {
        Long userId = Long.valueOf(user.get("id").toString());
        qaAnswerService.likeAnswer(id, userId);
        return Result.success(null);
    }

    /**
     * 取消点赞
     */
    @DeleteMapping("/{id}/like")
    @Operation(summary = "取消点赞回答")
    public Result<Void> unlikeAnswer(
            @PathVariable Long id,
            @CurrentUser Map<String, Object> user) {
        Long userId = Long.valueOf(user.get("id").toString());
        qaAnswerService.unlikeAnswer(id, userId);
        return Result.success(null);
    }
}
