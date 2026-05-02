package com.codehub.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.codehub.model.entity.BlogTag;

import java.util.List;

/**
 * 博客标签 Service 接口
 */
public interface BlogTagService extends IService<BlogTag> {

    /**
     * 获取所有标签列表
     */
    List<BlogTag> getAllList();

    /**
     * 获取标签列表（分页）
     */
    List<BlogTag> getList(Integer page, Integer size);

    /**
     * 创建标签
     */
    BlogTag createTag(BlogTag tag);

    /**
     * 更新标签
     */
    BlogTag updateTag(BlogTag tag);

    /**
     * 删除标签
     */
    void deleteTag(Long id);
}