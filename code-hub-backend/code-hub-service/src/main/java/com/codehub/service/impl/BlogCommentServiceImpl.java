package com.codehub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.codehub.common.BusinessException;
import com.codehub.common.ResultCode;
import com.codehub.mapper.BlogArticleMapper;
import com.codehub.mapper.BlogCommentMapper;
import com.codehub.mapper.SysUserMapper;
import com.codehub.model.entity.BlogArticle;
import com.codehub.model.entity.BlogComment;
import com.codehub.model.entity.SysUser;
import com.codehub.service.BlogCommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 博客评论 Service 实现类
 */
@Service
public class BlogCommentServiceImpl extends ServiceImpl<BlogCommentMapper, BlogComment> implements BlogCommentService {

    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private BlogArticleMapper blogArticleMapper;

    @Override
    public List<Map<String, Object>> getArticleComments(Long articleId, Integer page, Integer size) {
        // 获取顶级评论
        List<BlogComment> comments = page(new Page<>(page, size),
                new LambdaQueryWrapper<BlogComment>()
                        .eq(BlogComment::getArticleId, articleId)
                        .eq(BlogComment::getStatus, 1)
                        .eq(BlogComment::getParentId, 0)
                        .orderByDesc(BlogComment::getCreateTime))
                .getRecords();

        // 获取评论用户信息
        List<Map<String, Object>> result = new ArrayList<>();
        for (BlogComment comment : comments) {
            Map<String, Object> commentMap = new HashMap<>();
            commentMap.put("comment", comment);

            SysUser user = sysUserMapper.selectById(comment.getUserId());
            if (user != null) {
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("id", user.getId());
                userInfo.put("username", user.getUsername());
                userInfo.put("nickname", user.getNickname());
                userInfo.put("avatar", user.getAvatar());
                commentMap.put("user", userInfo);
            }

            // 获取子评论
            List<BlogComment> children = getChildrenComments(comment.getId());
            commentMap.put("children", children);

            result.add(commentMap);
        }

        return result;
    }

    private List<BlogComment> getChildrenComments(Long parentId) {
        List<BlogComment> children = list(new LambdaQueryWrapper<BlogComment>()
                .eq(BlogComment::getParentId, parentId)
                .eq(BlogComment::getStatus, 1)
                .orderByAsc(BlogComment::getCreateTime));

        // 添加用户信息
        for (BlogComment child : children) {
            SysUser user = sysUserMapper.selectById(child.getUserId());
            if (user != null) {
                child.setUserId(user.getId());
            }
        }

        return children;
    }

    @Override
    @Transactional
    public BlogComment createComment(BlogComment comment, Long userId) {
        comment.setUserId(userId);
        comment.setLikes(0);
        comment.setStatus(1);

        save(comment);

        // 更新文章评论数
        BlogArticle article = blogArticleMapper.selectById(comment.getArticleId());
        if (article != null) {
            article.setComments(article.getComments() + 1);
            blogArticleMapper.updateById(article);
        }

        return comment;
    }

    @Override
    @Transactional
    public void deleteComment(Long id, Long userId) {
        BlogComment exist = getById(id);
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "评论不存在");
        }
        if (!exist.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权限删除此评论");
        }

        // 逻辑删除
        exist.setStatus(0);
        updateById(exist);

        // 更新文章评论数
        BlogArticle article = blogArticleMapper.selectById(exist.getArticleId());
        if (article != null && article.getComments() > 0) {
            article.setComments(article.getComments() - 1);
            blogArticleMapper.updateById(article);
        }
    }

    @Override
    @Transactional
    public void likeComment(Long id) {
        BlogComment comment = getById(id);
        if (comment == null || comment.getStatus() == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND, "评论不存在");
        }

        comment.setLikes(comment.getLikes() + 1);
        updateById(comment);
    }
}