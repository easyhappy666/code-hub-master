package com.codehub.controller;

import com.codehub.common.Result;
import com.codehub.mapper.*;
import com.codehub.model.entity.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/**
 * 管理后台 - 数据统计
 */
@RestController
@RequestMapping("/admin/stats")
public class AdminStatsController {

    private final SysUserMapper sysUserMapper;
    private final QaQuestionMapper qaQuestionMapper;
    private final QaAnswerMapper qaAnswerMapper;
    private final BlogArticleMapper blogArticleMapper;
    private final ScoreRecordMapper scoreRecordMapper;

    public AdminStatsController(SysUserMapper sysUserMapper, QaQuestionMapper qaQuestionMapper,
                                QaAnswerMapper qaAnswerMapper, BlogArticleMapper blogArticleMapper,
                                ScoreRecordMapper scoreRecordMapper) {
        this.sysUserMapper = sysUserMapper;
        this.qaQuestionMapper = qaQuestionMapper;
        this.qaAnswerMapper = qaAnswerMapper;
        this.blogArticleMapper = blogArticleMapper;
        this.scoreRecordMapper = scoreRecordMapper;
    }

    /**
     * 获取数据概览
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        // 用户总数
        Long userCount = sysUserMapper.selectCount(null);
        
        // VIP用户数
        Long vipCount = sysUserMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getIsVip, 1));
        
        // 问答数
        Long questionCount = qaQuestionMapper.selectCount(new LambdaQueryWrapper<QaQuestion>()
                .eq(QaQuestion::getDeleted, 0));
        
        // 回答数
        Long answerCount = qaAnswerMapper.selectCount(new LambdaQueryWrapper<QaAnswer>()
                .eq(QaAnswer::getStatus, 1));
        
        // 文章数
        Long articleCount = blogArticleMapper.selectCount(new LambdaQueryWrapper<BlogArticle>()
                .eq(BlogArticle::getDeleted, 0));
        
        // 今日新增用户 - 简化处理，查询所有用户然后计算
        long todayNewUsers = 0;
        // 这里简化处理，实际应该添加 created_at 字段或使用其他方式
        
        Map<String, Object> result = new HashMap<>();
        result.put("userCount", userCount);
        result.put("vipCount", vipCount);
        result.put("questionCount", questionCount);
        result.put("answerCount", answerCount);
        result.put("articleCount", articleCount);
        result.put("todayNewUsers", todayNewUsers);
        
        return Result.success(result);
    }

    /**
     * 获取积分排行
     */
    @GetMapping("/scoreRanking")
    public Result<List<Map<String, Object>>> getScoreRanking(
            @RequestParam(defaultValue = "10") Integer limit) {
        
        List<SysUser> users = sysUserMapper.selectList(new LambdaQueryWrapper<SysUser>()
                .isNotNull(SysUser::getScore)
                .orderByDesc(SysUser::getScore)
                .last("LIMIT " + limit));
        
        List<Map<String, Object>> ranking = new ArrayList<>();
        for (int i = 0; i < users.size(); i++) {
            SysUser user = users.get(i);
            Map<String, Object> item = new HashMap<>();
            item.put("rank", i + 1);
            item.put("userId", user.getId());
            item.put("username", user.getUsername());
            item.put("nickname", user.getNickname());
            item.put("avatar", user.getAvatar());
            item.put("score", user.getScore());
            item.put("isVip", user.getIsVip());
            ranking.add(item);
        }
        
        return Result.success(ranking);
    }

    /**
     * 获取活跃用户（近7天有操作）
     */
    @GetMapping("/activeUsers")
    public Result<List<Map<String, Object>>> getActiveUsers(
            @RequestParam(defaultValue = "10") Integer limit) {
        
        // 简化处理：取最近登录的用户
        List<SysUser> users = sysUserMapper.selectList(new LambdaQueryWrapper<SysUser>()
                .isNotNull(SysUser::getLastLoginTime)
                .orderByDesc(SysUser::getLastLoginTime)
                .last("LIMIT " + limit));
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (SysUser user : users) {
            Map<String, Object> item = new HashMap<>();
            item.put("userId", user.getId());
            item.put("username", user.getUsername());
            item.put("nickname", user.getNickname());
            item.put("avatar", user.getAvatar());
            item.put("lastLoginTime", user.getLastLoginTime());
            result.add(item);
        }
        
        return Result.success(result);
    }
}