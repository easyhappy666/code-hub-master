package com.codehub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.codehub.common.BusinessException;
import com.codehub.common.ResultCode;
import com.codehub.mapper.BlogArticleMapper;
import com.codehub.mapper.BlogCollectMapper;
import com.codehub.mapper.BlogLikeMapper;
import com.codehub.mapper.SysUserMapper;
import com.codehub.model.entity.BlogArticle;
import com.codehub.model.entity.BlogCollect;
import com.codehub.model.entity.BlogLike;
import com.codehub.model.entity.SysUser;
import com.codehub.service.BlogArticleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 博客文章 Service 实现类
 */
@Service
public class BlogArticleServiceImpl extends ServiceImpl<BlogArticleMapper, BlogArticle> implements BlogArticleService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private BlogLikeMapper blogLikeMapper;

    @Autowired
    private BlogCollectMapper blogCollectMapper;

    @Override
    public Map<String, Object> getList(Integer page, Integer size, Long categoryId, String tag, Integer status, String keyword) {
        LambdaQueryWrapper<BlogArticle> wrapper = new LambdaQueryWrapper<>();
        
        // 默认查询已发布的文章
        wrapper.eq(BlogArticle::getDeleted, 0);

        if (categoryId != null) {
            wrapper.eq(BlogArticle::getCategoryId, categoryId);
        }
        if (tag != null && !tag.isEmpty()) {
            wrapper.like(BlogArticle::getTags, tag);
        }
        if (status != null) {
            wrapper.eq(BlogArticle::getStatus, status);
        } else {
            wrapper.eq(BlogArticle::getStatus, 1);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(BlogArticle::getTitle, keyword)
                    .or().like(BlogArticle::getContent, keyword));
        }

        wrapper.orderByDesc(BlogArticle::getPublishTime);

        Page<BlogArticle> pageResult = page(new Page<>(page, size), wrapper);
        
        // 批量查询作者信息，避免 N+1 问题
        List<Long> userIds = pageResult.getRecords().stream()
                .map(BlogArticle::getUserId)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, SysUser> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            sysUserMapper.selectBatchIds(userIds).forEach(u -> userMap.put(u.getId(), u));
        }
        
        List<Map<String, Object>> records = pageResult.getRecords().stream().map(article -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", article.getId());
            item.put("title", article.getTitle());
            item.put("summary", article.getSummary());
            item.put("coverImage", article.getCoverImage());
            item.put("tags", article.getTags());
            item.put("views", article.getViews());
            item.put("likes", article.getLikes());
            item.put("comments", article.getComments());
            item.put("collects", article.getCollects());
            item.put("categoryId", article.getCategoryId());
            item.put("status", article.getStatus());
            item.put("publishTime", article.getPublishTime());
            item.put("createTime", article.getCreateTime());
            
            SysUser user = userMap.get(article.getUserId());
            if (user != null) {
                Map<String, Object> author = new HashMap<>();
                author.put("id", user.getId());
                author.put("username", user.getUsername());
                author.put("nickname", user.getNickname());
                author.put("avatar", user.getAvatar());
                item.put("author", author);
            }
            return item;
        }).collect(Collectors.toList());
        
        Map<String, Object> result = new HashMap<>();
        result.put("records", records);
        result.put("total", pageResult.getTotal());
        result.put("pages", pageResult.getPages());
        result.put("current", pageResult.getCurrent());
        result.put("size", pageResult.getSize());
        return result;
    }

    @Override
    public List<BlogArticle> getRecommendList(Integer limit) {
        return list(new LambdaQueryWrapper<BlogArticle>()
                .eq(BlogArticle::getStatus, 1)
                .eq(BlogArticle::getDeleted, 0)
                .eq(BlogArticle::getIsRecommend, 1)
                .orderByDesc(BlogArticle::getViews)
                .last("LIMIT " + limit));
    }

    @Override
    public Map<String, Object> getArticleDetail(Long id) {
        BlogArticle article = getById(id);
        if (article == null || article.getDeleted() == 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文章不存在");
        }

        // 增加浏览数
        article.setViews(article.getViews() + 1);
        updateById(article);

        // 获取作者信息
        SysUser author = sysUserMapper.selectById(article.getUserId());

        Map<String, Object> result = new HashMap<>();
        result.put("article", article);
        if (author != null) {
            Map<String, Object> authorInfo = new HashMap<>();
            authorInfo.put("id", author.getId());
            authorInfo.put("username", author.getUsername());
            authorInfo.put("nickname", author.getNickname());
            authorInfo.put("avatar", author.getAvatar());
            authorInfo.put("bio", author.getBio());
            result.put("author", authorInfo);
        }

        return result;
    }

    @Override
    @Transactional
    public BlogArticle createArticle(BlogArticle article, Long userId) {
        article.setUserId(userId);
        article.setViews(0);
        article.setLikes(0);
        article.setComments(0);
        article.setCollects(0);

        if (article.getStatus() == 1) {
            article.setPublishTime(LocalDateTime.now());
        }

        save(article);
        return article;
    }

    @Override
    @Transactional
    public BlogArticle updateArticle(BlogArticle article, Long userId) {
        BlogArticle exist = getById(article.getId());
        if (exist == null || exist.getDeleted() == 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文章不存在");
        }
        if (!exist.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权限修改此文章");
        }

        if (article.getStatus() == 1 && exist.getStatus() != 1) {
            article.setPublishTime(LocalDateTime.now());
        }

        updateById(article);
        return article;
    }

    @Override
    @Transactional
    public void deleteArticle(Long id, Long userId) {
        BlogArticle exist = getById(id);
        if (exist == null || exist.getDeleted() == 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文章不存在");
        }
        if (!exist.getUserId().equals(userId)) {
            throw new BusinessException(ResultCode.FORBIDDEN, "无权限删除此文章");
        }

        // 逻辑删除
        exist.setDeleted(1);
        updateById(exist);
    }

    @Override
    public List<BlogArticle> getUserArticles(Long userId, Integer page, Integer size) {
        return page(new Page<>(page, size),
                new LambdaQueryWrapper<BlogArticle>()
                        .eq(BlogArticle::getUserId, userId)
                        .eq(BlogArticle::getDeleted, 0)
                        .orderByDesc(BlogArticle::getCreateTime))
                .getRecords();
    }

    @Override
    @Transactional
    public Map<String, Object> likeArticle(Long articleId, Long userId) {
        BlogArticle article = getById(articleId);
        if (article == null || article.getDeleted() == 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文章不存在");
        }

        Map<String, Object> result = new HashMap<>();

        // 检查是否已点赞
        LambdaQueryWrapper<BlogLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BlogLike::getUserId, userId)
               .eq(BlogLike::getArticleId, articleId);
        BlogLike existingLike = blogLikeMapper.selectOne(wrapper);

        boolean liked;
        if (existingLike != null) {
            // 取消点赞
            blogLikeMapper.deleteById(existingLike.getId());
            article.setLikes(Math.max(0, article.getLikes() - 1));
            liked = false;
        } else {
            // 添加点赞
            BlogLike like = new BlogLike();
            like.setUserId(userId);
            like.setArticleId(articleId);
            like.setCreateTime(LocalDateTime.now());
            blogLikeMapper.insert(like);
            article.setLikes(article.getLikes() + 1);
            liked = true;
        }

        updateById(article);
        result.put("liked", liked);
        result.put("likes", article.getLikes());
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> collectArticle(Long articleId, Long userId) {
        BlogArticle article = getById(articleId);
        if (article == null || article.getDeleted() == 1) {
            throw new BusinessException(ResultCode.NOT_FOUND, "文章不存在");
        }

        Map<String, Object> result = new HashMap<>();

        // 检查是否已收藏
        LambdaQueryWrapper<BlogCollect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BlogCollect::getUserId, userId)
               .eq(BlogCollect::getArticleId, articleId);
        BlogCollect existingCollect = blogCollectMapper.selectOne(wrapper);

        boolean collected;
        if (existingCollect != null) {
            // 取消收藏
            blogCollectMapper.deleteById(existingCollect.getId());
            article.setCollects(Math.max(0, article.getCollects() - 1));
            collected = false;
        } else {
            // 添加收藏
            BlogCollect collect = new BlogCollect();
            collect.setUserId(userId);
            collect.setArticleId(articleId);
            collect.setCreateTime(LocalDateTime.now());
            blogCollectMapper.insert(collect);
            article.setCollects(article.getCollects() + 1);
            collected = true;
        }

        updateById(article);
        result.put("collected", collected);
        result.put("collects", article.getCollects());
        return result;
    }

    @Override
    public boolean checkLikeStatus(Long articleId, Long userId) {
        LambdaQueryWrapper<BlogLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BlogLike::getUserId, userId)
               .eq(BlogLike::getArticleId, articleId);
        return blogLikeMapper.selectCount(wrapper) > 0;
    }

    @Override
    public boolean checkCollectStatus(Long articleId, Long userId) {
        LambdaQueryWrapper<BlogCollect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BlogCollect::getUserId, userId)
               .eq(BlogCollect::getArticleId, articleId);
        return blogCollectMapper.selectCount(wrapper) > 0;
    }

    @Override
    public List<Map<String, Object>> getUserCollectedArticles(Long userId) {
        // 查询用户收藏的文章ID列表
        LambdaQueryWrapper<BlogCollect> collectWrapper = new LambdaQueryWrapper<>();
        collectWrapper.eq(BlogCollect::getUserId, userId)
                      .orderByDesc(BlogCollect::getCreateTime);
        List<BlogCollect> collects = blogCollectMapper.selectList(collectWrapper);

        if (collects.isEmpty()) {
            return new ArrayList<>();
        }

        // 获取文章ID列表
        List<Long> articleIds = collects.stream()
                .map(BlogCollect::getArticleId)
                .collect(Collectors.toList());

        // 查询文章详情
        List<BlogArticle> articles = list(new LambdaQueryWrapper<BlogArticle>()
                .in(BlogArticle::getId, articleIds)
                .eq(BlogArticle::getDeleted, 0));

        // 构建文章ID到文章的映射
        Map<Long, BlogArticle> articleMap = articles.stream()
                .collect(Collectors.toMap(BlogArticle::getId, a -> a));

        // 按收藏时间顺序返回
        List<Map<String, Object>> result = new ArrayList<>();
        for (BlogCollect collect : collects) {
            BlogArticle article = articleMap.get(collect.getArticleId());
            if (article != null) {
                Map<String, Object> item = new HashMap<>();
                item.put("id", article.getId());
                item.put("title", article.getTitle());
                item.put("coverImage", article.getCoverImage());
                item.put("summary", article.getSummary());
                item.put("views", article.getViews());
                item.put("likes", article.getLikes());
                item.put("comments", article.getComments());
                item.put("publishTime", article.getPublishTime());
                item.put("collectTime", collect.getCreateTime());
                result.add(item);
            }
        }

        return result;
    }
}