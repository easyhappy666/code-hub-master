package com.codehub.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.codehub.model.entity.BlogCategory;

import java.util.List;

/**
 * 博客分类 Service 接口
 */
public interface BlogCategoryService extends IService<BlogCategory> {

    /**
     * 获取所有启用的分类列表
     */
    List<BlogCategory> getEnabledList();

    /**
     * 获取分类列表（分页）
     */
    List<BlogCategory> getList(Integer page, Integer size);

    /**
     * 创建分类
     */
    BlogCategory createCategory(BlogCategory category);

    /**
     * 更新分类
     */
    BlogCategory updateCategory(BlogCategory category);

    /**
     * 删除分类
     */
    void deleteCategory(Long id);
}