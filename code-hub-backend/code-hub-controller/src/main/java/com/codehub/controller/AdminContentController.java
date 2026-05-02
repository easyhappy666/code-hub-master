package com.codehub.controller;

import com.codehub.common.CurrentUser;
import com.codehub.common.Result;
import com.codehub.mapper.*;
import com.codehub.model.entity.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 管理后台 - 内容审核
 */
@RestController
@RequestMapping("/admin/content")
public class AdminContentController {

    private final ReportMapper reportMapper;
    private final QaQuestionMapper qaQuestionMapper;
    private final QaAnswerMapper qaAnswerMapper;
    private final BlogArticleMapper blogArticleMapper;
    private final BlogCommentMapper blogCommentMapper;

    public AdminContentController(ReportMapper reportMapper, QaQuestionMapper qaQuestionMapper,
                                  QaAnswerMapper qaAnswerMapper, BlogArticleMapper blogArticleMapper,
                                  BlogCommentMapper blogCommentMapper) {
        this.reportMapper = reportMapper;
        this.qaQuestionMapper = qaQuestionMapper;
        this.qaAnswerMapper = qaAnswerMapper;
        this.blogArticleMapper = blogArticleMapper;
        this.blogCommentMapper = blogCommentMapper;
    }

    /**
     * 举报列表
     */
    @GetMapping("/reports")
    public Result<Map<String, Object>> getReportList(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        
        Page<Report> p = new Page<>(page, size);
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Report::getStatus, status);
        }
        wrapper.orderByDesc(Report::getCreatedAt);
        
        Page<Report> result = reportMapper.selectPage(p, wrapper);
        
        Map<String, Object> data = new HashMap<>();
        data.put("list", result.getRecords());
        data.put("total", result.getTotal());
        
        return Result.success(data);
    }

    /**
     * 处理举报
     */
    @PostMapping("/reports/{id}/handle")
    public Result<Void> handleReport(
            @PathVariable Long id,
            @RequestParam Integer result, // 1-删除内容 2-忽略
            @CurrentUser Map<String, Object> user) {
        
        Report report = reportMapper.selectById(id);
        if (report == null) return Result.error("举报不存在");
        
        Long adminId = Long.valueOf(user.get("id").toString());
        
        // 更新举报状态
        report.setStatus(1); // 已处理
        report.setHandlerId(adminId);
        report.setHandleResult(result == 1 ? "已删除相关内容" : "经审核，举报无效");
        report.setHandledAt(LocalDateTime.now());
        reportMapper.updateById(report);
        
        // 如果是删除内容，根据目标类型删除
        if (result == 1) {
            deleteContent(report.getTargetType(), report.getTargetId());
        }
        
        return Result.success(null);
    }

    private void deleteContent(String targetType, Long targetId) {
        switch (targetType) {
            case "question" -> {
                var q = new QaQuestion();
                q.setId(targetId);
                q.setDeleted(1);
                qaQuestionMapper.updateById(q);
            }
            case "answer" -> {
                var a = new QaAnswer();
                a.setId(targetId);
                a.setStatus(0); // 禁用
                qaAnswerMapper.updateById(a);
            }
            case "article" -> {
                var a = new BlogArticle();
                a.setId(targetId);
                a.setDeleted(1);
                blogArticleMapper.updateById(a);
            }
            case "comment" -> {
                var c = new BlogComment();
                c.setId(targetId);
                c.setStatus(0); // 禁用
                blogCommentMapper.updateById(c);
            }
        }
    }

    /**
     * 问题列表
     */
    @GetMapping("/questions")
    public Result<Map<String, Object>> getQuestionList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Page<QaQuestion> p = new Page<>(page, size);
        LambdaQueryWrapper<QaQuestion> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QaQuestion::getDeleted, 0).orderByDesc(QaQuestion::getCreateTime);
        Page<QaQuestion> result = qaQuestionMapper.selectPage(p, wrapper);
        Map<String, Object> data = new HashMap<>();
        data.put("list", result.getRecords());
        data.put("total", result.getTotal());
        return Result.success(data);
    }

    /**
     * 回答列表
     */
    @GetMapping("/answers")
    public Result<Map<String, Object>> getAnswerList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Page<QaAnswer> p = new Page<>(page, size);
        LambdaQueryWrapper<QaAnswer> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QaAnswer::getStatus, 1).orderByDesc(QaAnswer::getCreateTime);
        Page<QaAnswer> result = qaAnswerMapper.selectPage(p, wrapper);
        Map<String, Object> data = new HashMap<>();
        data.put("list", result.getRecords());
        data.put("total", result.getTotal());
        return Result.success(data);
    }

    /**
     * 文章列表
     */
    @GetMapping("/articles")
    public Result<Map<String, Object>> getArticleList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        Page<BlogArticle> p = new Page<>(page, size);
        LambdaQueryWrapper<BlogArticle> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BlogArticle::getDeleted, 0).orderByDesc(BlogArticle::getCreateTime);
        Page<BlogArticle> result = blogArticleMapper.selectPage(p, wrapper);
        Map<String, Object> data = new HashMap<>();
        data.put("list", result.getRecords());
        data.put("total", result.getTotal());
        return Result.success(data);
    }

    /**
     * 删除问题
     */
    @DeleteMapping("/questions/{id}")
    public Result<Void> deleteQuestion(@PathVariable Long id) {
        var q = new QaQuestion();
        q.setId(id);
        q.setDeleted(1);
        qaQuestionMapper.updateById(q);
        return Result.success(null);
    }

    /**
     * 删除回答
     */
    @DeleteMapping("/answers/{id}")
    public Result<Void> deleteAnswer(@PathVariable Long id) {
        var a = new QaAnswer();
        a.setId(id);
        a.setStatus(0); // 禁用
        qaAnswerMapper.updateById(a);
        return Result.success(null);
    }

    /**
     * 删除文章
     */
    @DeleteMapping("/articles/{id}")
    public Result<Void> deleteArticle(@PathVariable Long id) {
        var a = new BlogArticle();
        a.setId(id);
        a.setDeleted(1);
        blogArticleMapper.updateById(a);
        return Result.success(null);
    }

    /**
     * 删除评论
     */
    @DeleteMapping("/comments/{id}")
    public Result<Void> deleteComment(@PathVariable Long id) {
        var c = new BlogComment();
        c.setId(id);
        c.setStatus(0); // 禁用
        blogCommentMapper.updateById(c);
        return Result.success(null);
    }
}
