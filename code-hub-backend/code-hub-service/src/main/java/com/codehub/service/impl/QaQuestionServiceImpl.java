package com.codehub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.codehub.common.BusinessException;
import com.codehub.mapper.QaQuestionLikeMapper;
import com.codehub.mapper.QaQuestionMapper;
import com.codehub.mapper.SysUserMapper;
import com.codehub.model.entity.QaQuestion;
import com.codehub.model.entity.QaQuestionLike;
import com.codehub.model.entity.SysUser;
import com.codehub.service.QaQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 问答问题 Service 实现
 */
@Service
public class QaQuestionServiceImpl extends ServiceImpl<QaQuestionMapper, QaQuestion> implements QaQuestionService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private QaQuestionLikeMapper questionLikeMapper;

    @Override
    public Map<String, Object> getQuestionList(Integer page, Integer size, Long categoryId, String tag, Integer status, String keyword, String sort) {
        LambdaQueryWrapper<QaQuestion> wrapper = new LambdaQueryWrapper<QaQuestion>()
                .eq(QaQuestion::getDeleted, 0);

        if (categoryId != null) {
            wrapper.eq(QaQuestion::getCategoryId, categoryId);
        }
        if (status != null) {
            wrapper.eq(QaQuestion::getStatus, status);
        }
        if (StringUtils.hasText(tag)) {
            wrapper.like(QaQuestion::getTags, tag);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(QaQuestion::getTitle, keyword).or().like(QaQuestion::getContent, keyword));
        }

        // 排序
        if ("hot".equals(sort)) {
            wrapper.orderByDesc(QaQuestion::getViews).orderByDesc(QaQuestion::getAnswerCount);
        } else if ("bounty".equals(sort)) {
            wrapper.orderByDesc(QaQuestion::getBounty);
        } else if ("unanswered".equals(sort)) {
            wrapper.eq(QaQuestion::getAnswerCount, 0).orderByDesc(QaQuestion::getCreateTime);
        } else {
            wrapper.orderByDesc(QaQuestion::getIsTop).orderByDesc(QaQuestion::getCreateTime);
        }

        Page<QaQuestion> pageResult = page(new Page<>(page, size), wrapper);
        List<QaQuestion> records = pageResult.getRecords();

        // 拼装用户信息
        List<Map<String, Object>> list = records.stream().map(q -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", q.getId());
            map.put("title", q.getTitle());
            map.put("content", q.getContent() != null && q.getContent().length() > 200
                    ? q.getContent().substring(0, 200) + "..." : q.getContent());
            map.put("tags", q.getTags());
            map.put("bounty", q.getBounty());
            map.put("views", q.getViews());
            map.put("answerCount", q.getAnswerCount());
            map.put("status", q.getStatus());
            map.put("bestAnswerId", q.getBestAnswerId());
            map.put("isTop", q.getIsTop());
            map.put("categoryId", q.getCategoryId());
            map.put("createTime", q.getCreateTime());

            // 查询用户信息
            SysUser user = sysUserMapper.selectById(q.getUserId());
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

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", pageResult.getTotal());
        result.put("page", page);
        result.put("size", size);
        result.put("pages", pageResult.getPages());
        return result;
    }

    @Override
    public Map<String, Object> getQuestionDetail(Long id) {
        QaQuestion question = getById(id);
        if (question == null || question.getDeleted() == 1) {
            throw new BusinessException("问题不存在");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", question.getId());
        result.put("title", question.getTitle());
        result.put("content", question.getContent());
        result.put("tags", question.getTags());
        result.put("bounty", question.getBounty());
        result.put("views", question.getViews());
        result.put("answerCount", question.getAnswerCount());
        result.put("status", question.getStatus());
        result.put("bestAnswerId", question.getBestAnswerId());
        result.put("categoryId", question.getCategoryId());
        result.put("isTop", question.getIsTop());
        result.put("createTime", question.getCreateTime());
        result.put("updateTime", question.getUpdateTime());

        SysUser user = sysUserMapper.selectById(question.getUserId());
        if (user != null) {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("username", user.getUsername());
            userMap.put("nickname", user.getNickname());
            userMap.put("avatar", user.getAvatar());
            userMap.put("bio", user.getBio());
            result.put("user", userMap);
        }
        return result;
    }

    @Override
    @Transactional
    public QaQuestion createQuestion(QaQuestion question, Long userId) {
        question.setUserId(userId);
        question.setViews(0);
        question.setAnswerCount(0);
        question.setLikes(0);
        question.setStatus(1);
        question.setIsTop(0);
        question.setDeleted(0);
        if (question.getBounty() == null) question.setBounty(0);
        save(question);
        return question;
    }

    @Override
    @Transactional
    public QaQuestion updateQuestion(QaQuestion question, Long userId) {
        QaQuestion old = getById(question.getId());
        if (old == null || !old.getUserId().equals(userId)) {
            throw new BusinessException("无权修改此问题");
        }
        updateById(question);
        return getById(question.getId());
    }

    @Override
    @Transactional
    public void deleteQuestion(Long id, Long userId) {
        QaQuestion question = getById(id);
        if (question == null || !question.getUserId().equals(userId)) {
            throw new BusinessException("无权删除此问题");
        }
        question.setDeleted(1);
        updateById(question);
    }

    @Override
    public void incrementViews(Long id) {
        QaQuestion question = getById(id);
        if (question != null) {
            question.setViews(question.getViews() + 1);
            updateById(question);
        }
    }

    @Override
    public List<QaQuestion> getUserQuestions(Long userId, Integer page, Integer size) {
        return page(new Page<>(page, size),
                new LambdaQueryWrapper<QaQuestion>()
                        .eq(QaQuestion::getUserId, userId)
                        .eq(QaQuestion::getDeleted, 0)
                        .orderByDesc(QaQuestion::getCreateTime))
                .getRecords();
    }

    @Override
    @Transactional
    public void closeQuestion(Long id, Long userId) {
        QaQuestion question = getById(id);
        if (question == null || !question.getUserId().equals(userId)) {
            throw new BusinessException("无权操作此问题");
        }
        question.setStatus(0);
        updateById(question);
    }

    @Override
    @Transactional
    public Map<String, Object> likeQuestion(Long questionId, Long userId) {
        QaQuestion question = getById(questionId);
        if (question == null || question.getDeleted() == 1) {
            throw new BusinessException("问题不存在");
        }

        Map<String, Object> result = new HashMap<>();

        // 检查是否已点赞
        LambdaQueryWrapper<QaQuestionLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QaQuestionLike::getUserId, userId)
               .eq(QaQuestionLike::getQuestionId, questionId);
        QaQuestionLike existingLike = questionLikeMapper.selectOne(wrapper);

        boolean liked;
        if (existingLike != null) {
            // 取消点赞
            questionLikeMapper.deleteById(existingLike.getId());
            question.setLikes(Math.max(0, question.getLikes() - 1));
            liked = false;
        } else {
            // 添加点赞
            QaQuestionLike like = new QaQuestionLike();
            like.setUserId(userId);
            like.setQuestionId(questionId);
            like.setCreateTime(LocalDateTime.now());
            questionLikeMapper.insert(like);
            question.setLikes(question.getLikes() + 1);
            liked = true;
        }

        updateById(question);
        result.put("liked", liked);
        result.put("likes", question.getLikes());
        return result;
    }

    @Override
    public boolean checkQuestionLikeStatus(Long questionId, Long userId) {
        LambdaQueryWrapper<QaQuestionLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QaQuestionLike::getUserId, userId)
               .eq(QaQuestionLike::getQuestionId, questionId);
        return questionLikeMapper.selectCount(wrapper) > 0;
    }
}
