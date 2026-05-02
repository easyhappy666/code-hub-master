package com.codehub.service;

import com.codehub.model.entity.AiChatMessage;
import com.codehub.model.entity.AiChatSession;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Map;

/**
 * AI 问答 Service 接口
 */
public interface AiChatService {

    /** 获取用户的会话列表 */
    List<AiChatSession> getSessionList(Long userId);

    /** 创建新会话 */
    AiChatSession createSession(Long userId, String title);

    /** 获取会话的消息历史 */
    List<AiChatMessage> getMessages(Long sessionId, Long userId);

    /** 流式问答（返回 Flux<String>） */
    Flux<String> chat(Long sessionId, String userMessage, Long userId);

    /** 删除会话 */
    void deleteSession(Long sessionId, Long userId);

    /** 更新会话标题 */
    void updateSessionTitle(Long sessionId, String title, Long userId);
}
