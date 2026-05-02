package com.codehub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.codehub.common.BusinessException;
import com.codehub.common.ResultCode;
import com.codehub.mapper.BlogCategoryMapper;
import com.codehub.model.entity.BlogCategory;
import com.codehub.service.BlogCategoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 博客分类 Service 实现类
 */
@Service
public class BlogCategoryServiceImpl extends ServiceImpl<BlogCategoryMapper, BlogCategory> implements BlogCategoryService {

    @Override
    public List<BlogCategory> getEnabledList() {
        return list(new LambdaQueryWrapper<BlogCategory>()
                .eq(BlogCategory::getStatus, 1)
                .orderByAsc(BlogCategory::getSort));
    }

    @Override
    public List<BlogCategory> getList(Integer page, Integer size) {
        return page(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page, size),
                new LambdaQueryWrapper<BlogCategory>()
                        .orderByAsc(BlogCategory::getSort))
                .getRecords();
    }

    @Override
    @Transactional
    public BlogCategory createCategory(BlogCategory category) {
        // 检查名称是否已存在
        long count = count(new LambdaQueryWrapper<BlogCategory>()
                .eq(BlogCategory::getName, category.getName()));
        if (count > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "分类名称已存在");
        }
        save(category);
        return category;
    }

    @Override
    @Transactional
    public BlogCategory updateCategory(BlogCategory category) {
        // 检查分类是否存在
        BlogCategory exist = getById(category.getId());
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "分类不存在");
        }
        // 检查名称是否重复
        long count = count(new LambdaQueryWrapper<BlogCategory>()
                .eq(BlogCategory::getName, category.getName())
                .ne(BlogCategory::getId, category.getId()));
        if (count > 0) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "分类名称已存在");
        }
        updateById(category);
        return category;
    }

    @Override
    @Transactional
    public void deleteCategory(Long id) {
        // 检查分类是否存在
        BlogCategory exist = getById(id);
        if (exist == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "分类不存在");
        }
        removeById(id);
    }
}