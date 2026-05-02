package com.codehub.controller;

import com.codehub.common.Result;
import com.codehub.model.entity.BlogTag;
import com.codehub.service.BlogTagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 博客标签 Controller
 */
@RestController
@RequestMapping("/blog/tag")
public class BlogTagController {

    @Autowired
    private BlogTagService blogTagService;

    /**
     * 获取所有标签
     */
    @GetMapping("/list")
    public Result<List<BlogTag>> getTagList() {
        return Result.success(blogTagService.getAllList());
    }

    /**
     * 获取标签列表（分页）
     */
    @GetMapping
    public Result<List<BlogTag>> getTags(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(blogTagService.getList(page, size));
    }

    /**
     * 创建标签
     */
    @PostMapping
    public Result<BlogTag> createTag(@RequestBody BlogTag tag) {
        return Result.success(blogTagService.createTag(tag));
    }

    /**
     * 更新标签
     */
    @PutMapping("/{id}")
    public Result<BlogTag> updateTag(
            @PathVariable Long id,
            @RequestBody BlogTag tag) {
        tag.setId(id);
        return Result.success(blogTagService.updateTag(tag));
    }

    /**
     * 删除标签
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteTag(@PathVariable Long id) {
        blogTagService.deleteTag(id);
        return Result.success(null);
    }
}