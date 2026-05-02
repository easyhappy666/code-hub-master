package com.codehub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.codehub.common.BusinessException;
import com.codehub.mapper.QaAnswerMapper;
import com.codehub.mapper.QaQuestionMapper;
import com.codehub.mapper.SysUserMapper;
import com.codehub.model.entity.QaAnswer;
import com.codehub.model.entity.QaQuestion;
import com.codehub.model.entity.SysUser;
import com.codehub.service.QaAnswerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 问答回答 Service 实现
 */
@Service
public class QaAnswerServiceImpl extends ServiceImpl<QaAnswerMapper, QaAnswer> implements QaAnswerService {

    @Autowired
    private QaQuestionMapper qaQuestionMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Override
    public List<Map<String, Object>> getAnswersByQuestion(Long questionId, Long currentUserId) {
        List<QaAnswer> answers = list(new LambdaQueryWrapper<QaAnswer>()
                .eq(QaAnswer::getQuestionId, questionId)
                .eq(QaAnswer::getStatus, 1)
                .orderByDesc(QaAnswer::getIsBest)
                .orderByDesc(QaAnswer::getLikes)
                .orderByAsc(QaAnswer::getCreateTime));

        return answers.stream().map(answer -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", answer.getId());
            map.put("questionId", answer.getQuestionId());
            map.put("content", answer.getContent());
            map.put("likes", answer.getLikes());
            map.put("isBest", answer.getIsBest());
            map.put("createTime", answer.getCreateTime());
            map.put("updateTime", answer.getUpdateTime());

            SysUser user = sysUserMapper.selectById(answer.getUserId());
            if (user != null) {
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("id", user.getId());
                userMap.put("username", user.getUsername());
                userMap.put("nickname", user.getNickname());
                userMap.put("avatar", user.getAvatar());
                map.put("user", userMap);
            }
            return map;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public QaAnswer createAnswer(QaAnswer answer, Long userId) {
        QaQuestion question = qaQuestionMapper.selectById(answer.getQuestionId());
        if (question == null || question.getDeleted() == 1) {
            throw new BusinessException("问题不存在");
        }
        if (question.getStatus() == 0) {
            throw new BusinessException("该问题已关闭，无法回答");
        }

        answer.setUserId(userId);
        answer.setLikes(0);
        answer.setIsBest(0);
        answer.setStatus(1);
        save(answer);

        // 更新问题回答数
        question.setAnswerCount(question.getAnswerCount() + 1);
        qaQuestionMapper.updateById(question);

        return answer;
    }

    @Override
    @Transactional
    public QaAnswer updateAnswer(QaAnswer answer, Long userId) {
        QaAnswer old = getById(answer.getId());
        if (old == null || !old.getUserId().equals(userId)) {
            throw new BusinessException("无权修改此回答");
        }
        updateById(answer);
        return getById(answer.getId());
    }

    @Override
    @Transactional
    public void deleteAnswer(Long id, Long userId) {
        QaAnswer answer = getById(id);
        if (answer == null || !answer.getUserId().equals(userId)) {
            throw new BusinessException("无权删除此回答");
        }
        answer.setStatus(0);
        updateById(answer);

        // 更新问题回答数
        QaQuestion question = qaQuestionMapper.selectById(answer.getQuestionId());
        if (question != null && question.getAnswerCount() > 0) {
            question.setAnswerCount(question.getAnswerCount() - 1);
            qaQuestionMapper.updateById(question);
        }
    }

    @Override
    @Transactional
    public void acceptBestAnswer(Long questionId, Long answerId, Long userId) {
        QaQuestion question = qaQuestionMapper.selectById(questionId);
        if (question == null || !question.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此问题");
        }
        if (question.getStatus() == 2) {
            throw new BusinessException("该问题已有最佳答案");
        }

        QaAnswer answer = getById(answerId);
        if (answer == null || !answer.getQuestionId().equals(questionId)) {
            throw new BusinessException("回答不存在");
        }

        // 重置所有回答的 isBest
        update(new LambdaUpdateWrapper<QaAnswer>()
                .eq(QaAnswer::getQuestionId, questionId)
                .set(QaAnswer::getIsBest, 0));

        // 设置最佳答案
        answer.setIsBest(1);
        updateById(answer);

        // 更新问题状态
        question.setBestAnswerId(answerId);
        question.setStatus(2);
        qaQuestionMapper.updateById(question);
    }

    @Override
    @Transactional
    public void likeAnswer(Long answerId, Long userId) {
        QaAnswer answer = getById(answerId);
        if (answer == null) throw new BusinessException("回答不存在");
        answer.setLikes(answer.getLikes() + 1);
        updateById(answer);
    }

    @Override
    @Transactional
    public void unlikeAnswer(Long answerId, Long userId) {
        QaAnswer answer = getById(answerId);
        if (answer == null) throw new BusinessException("回答不存在");
        if (answer.getLikes() > 0) {
            answer.setLikes(answer.getLikes() - 1);
            updateById(answer);
        }
    }
}
