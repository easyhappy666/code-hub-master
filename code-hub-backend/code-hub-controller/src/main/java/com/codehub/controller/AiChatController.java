package com.codehub.controller;

import com.codehub.common.CurrentUser;
import com.codehub.common.Result;
import com.codehub.model.entity.AiChatMessage;
import com.codehub.model.entity.AiChatSession;
import com.codehub.service.AiChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

/**
 * AI 问答 Controller
 */
@RestController
@RequestMapping("/ai/chat")
@Tag(name = "AI 问答", description = "AI 智能问答（基于 Ollama qwen2.5:3b）")
public class AiChatController {

    @Autowired
    private AiChatService aiChatService;

    /**
     * 获取会话列表
     */
    @GetMapping("/sessions")
    @Operation(summary = "获取会话列表")
    public Result<List<AiChatSession>> getSessions(@CurrentUser Map<String, Object> user) {
        Long userId = Long.valueOf(user.get("id").toString());
        return Result.success(aiChatService.getSessionList(userId));
    }

    /**
     * 创建新会话
     */
    @PostMapping("/sessions")
    @Operation(summary = "创建新会话")
    public Result<AiChatSession> createSession(
            @RequestBody(required = false) Map<String, String> body,
            @CurrentUser Map<String, Object> user) {
        Long userId = Long.valueOf(user.get("id").toString());
        String title = body != null ? body.get("title") : null;
        return Result.success(aiChatService.createSession(userId, title));
    }

    /**
     * 获取会话消息历史
     */
    @GetMapping("/sessions/{sessionId}/messages")
    @Operation(summary = "获取会话消息历史")
    public Result<List<AiChatMessage>> getMessages(
            @PathVariable Long sessionId,
            @CurrentUser Map<String, Object> user) {
        Long userId = Long.valueOf(user.get("id").toString());
        return Result.success(aiChatService.getMessages(sessionId, userId));
    }

    /**
     * 流式问答（SSE）
     */
    @PostMapping(value = "/sessions/{sessionId}/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(summary = "流式问答（SSE）")
    public Flux<String> chat(
            @PathVariable Long sessionId,
            @RequestBody Map<String, String> body,
            @CurrentUser Map<String, Object> user) {
        Long userId = Long.valueOf(user.get("id").toString());
        String message = body.get("message");
        return aiChatService.chat(sessionId, message, userId);
    }

    /**
     * 删除会话
     */
    @DeleteMapping("/sessions/{sessionId}")
    @Operation(summary = "删除会话")
    public Result<Void> deleteSession(
            @PathVariable Long sessionId,
            @CurrentUser Map<String, Object> user) {
        Long userId = Long.valueOf(user.get("id").toString());
        aiChatService.deleteSession(sessionId, userId);
        return Result.success(null);
    }

    /**
     * 更新会话标题
     */
    @PutMapping("/sessions/{sessionId}/title")
    @Operation(summary = "更新会话标题")
    public Result<Void> updateTitle(
            @PathVariable Long sessionId,
            @RequestBody Map<String, String> body,
            @CurrentUser Map<String, Object> user) {
        Long userId = Long.valueOf(user.get("id").toString());
        aiChatService.updateSessionTitle(sessionId, body.get("title"), userId);
        return Result.success(null);
    }
}
