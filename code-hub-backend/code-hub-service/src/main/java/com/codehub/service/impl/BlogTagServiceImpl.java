package com.codehub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.codehub.common.BusinessException;
import com.codehub.common.ResultCode;
import com.codehub.mapper.BlogTagMapper;
import com.codehub.model.entity.BlogTag;
import com.codehub.service.BlogTagService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 博客标签 Service 实现类
 */
@Service
public class BlogTagServiceImpl extends ServiceImpl<BlogTagMapper, BlogTag> implements BlogTagService {

    @Override
    public List<BlogTag> getAllList() {
        return list(new LambdaQueryWrapper<BlogTag>()
                .orderByDesc(BlogTag::getArticleCount));
    }

    @Override
    public List<BlogTag> getList(Integer page, Integer size) {
        return page(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size),
                new LambdaQueryWrapper<BlogTag>()
                        .orderByDesc(BlogTag::getArticleCount))
                .getRecords();
    }

    @Override
    @Transactional
    public BlogTag createTag(BlogTag tag) {
        // 检查名称是否已存在
        long count = count(new LambdaQueryWrapper<BlogTag>()
                .eq(BlogTag::getName, tag.getName()));
        if (count > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "标签名称已存在");
        }
        tag.setArticleCount(0);
        save(tag);
        return tag;
    }

    @Override
    @Transactional
    public BlogTag updateTag(BlogTag tag) {
        // 检查标签是否存在
        BlogTag exist = getById(tag.getId());
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "标签不存在");
        }
        // 检查名称是否重复
        long count = count(new LambdaQueryWrapper<BlogTag>()
                .eq(BlogTag::getName, tag.getName())
                .ne(BlogTag::getId, tag.getId()));
        if (count > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "标签名称已存在");
        }
        updateById(tag);
        return tag;
    }

    @Override
    @Transactional
    public void deleteTag(Long id) {
        // 检查标签是否存在
        BlogTag exist = getById(id);
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "标签不存在");
        }
        removeById(id);
    }
}