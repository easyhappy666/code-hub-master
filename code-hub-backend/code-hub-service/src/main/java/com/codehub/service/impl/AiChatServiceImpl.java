package com.codehub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.codehub.common.BusinessException;
import com.codehub.mapper.AiChatMessageMapper;
import com.codehub.mapper.AiChatSessionMapper;
import com.codehub.model.entity.AiChatMessage;
import com.codehub.model.entity.AiChatSession;
import com.codehub.service.AiChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * AI 问答 Service 实现（基于 Spring AI + Ollama）
 */
@Slf4j
@Service
public class AiChatServiceImpl implements AiChatService {

    @Autowired
    private AiChatSessionMapper sessionMapper;

    @Autowired
    private AiChatMessageMapper messageMapper;

    @Autowired
    private ChatClient chatClient;

    @Override
    public List<AiChatSession> getSessionList(Long userId) {
        return sessionMapper.selectList(new LambdaQueryWrapper<AiChatSession>()
                .eq(AiChatSession::getUserId, userId)
                .eq(AiChatSession::getStatus, 1)
                .orderByDesc(AiChatSession::getUpdateTime));
    }

    @Override
    @Transactional
    public AiChatSession createSession(Long userId, String title) {
        AiChatSession session = new AiChatSession();
        session.setUserId(userId);
        session.setTitle(title != null && !title.isBlank() ? title : "新对话");
        session.setModel("qwen2.5:3b");
        session.setStatus(1);
        sessionMapper.insert(session);
        return session;
    }

    @Override
    public List<AiChatMessage> getMessages(Long sessionId, Long userId) {
        // 验证会话归属
        AiChatSession session = sessionMapper.selectById(sessionId);
        if (session == null || !session.getUserId().equals(userId)) {
            throw new BusinessException("会话不存在");
        }
        return messageMapper.selectList(new LambdaQueryWrapper<AiChatMessage>()
                .eq(AiChatMessage::getSessionId, sessionId)
                .orderByAsc(AiChatMessage::getCreateTime));
    }

    @Override
    @Transactional
    public Flux<String> chat(Long sessionId, String userMessage, Long userId) {
        // 验证会话归属
        AiChatSession session = sessionMapper.selectById(sessionId);
        if (session == null || !session.getUserId().equals(userId)) {
            throw new BusinessException("会话不存在");
        }

        // 保存用户消息
        AiChatMessage userMsg = new AiChatMessage();
        userMsg.setSessionId(sessionId);
        userMsg.setUserId(userId);
        userMsg.setRole("user");
        userMsg.setContent(userMessage);
        messageMapper.insert(userMsg);

        // 更新会话标题（取第一条消息的前20字）
        if ("新对话".equals(session.getTitle()) && userMessage.length() > 0) {
            session.setTitle(userMessage.length() > 20 ? userMessage.substring(0, 20) + "..." : userMessage);
            sessionMapper.updateById(session);
        }

        // 构建历史消息上下文（最近10条）
        List<AiChatMessage> history = messageMapper.selectList(
                new LambdaQueryWrapper<AiChatMessage>()
                        .eq(AiChatMessage::getSessionId, sessionId)
                        .orderByDesc(AiChatMessage::getCreateTime)
                        .last("LIMIT 20"));

        // 反转为正序
        List<Message> messages = new ArrayList<>();
        for (int i = history.size() - 1; i >= 0; i--) {
            AiChatMessage msg = history.get(i);
            if ("user".equals(msg.getRole())) {
                messages.add(new UserMessage(msg.getContent()));
            } else {
                messages.add(new AssistantMessage(msg.getContent()));
            }
        }

        // 流式调用 AI
        StringBuilder fullResponse = new StringBuilder();
        return chatClient.prompt(new Prompt(messages))
                .stream()
                .content()
                .doOnNext(fullResponse::append)
                .doOnComplete(() -> {
                    // 保存 AI 回复
                    AiChatMessage aiMsg = new AiChatMessage();
                    aiMsg.setSessionId(sessionId);
                    aiMsg.setUserId(userId);
                    aiMsg.setRole("assistant");
                    aiMsg.setContent(fullResponse.toString());
                    messageMapper.insert(aiMsg);
                })
                .doOnError(e -> log.error("AI 问答出错: {}", e.getMessage()));
    }

    @Override
    @Transactional
    public void deleteSession(Long sessionId, Long userId) {
        AiChatSession session = sessionMapper.selectById(sessionId);
        if (session == null || !session.getUserId().equals(userId)) {
            throw new BusinessException("会话不存在");
        }
        session.setStatus(0);
        sessionMapper.updateById(session);
    }

    @Override
    @Transactional
    public void updateSessionTitle(Long sessionId, String title, Long userId) {
        AiChatSession session = sessionMapper.selectById(sessionId);
        if (session == null || !session.getUserId().equals(userId)) {
            throw new BusinessException("会话不存在");
        }
        session.setTitle(title);
        sessionMapper.updateById(session);
    }
}
