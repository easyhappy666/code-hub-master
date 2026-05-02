package com.codehub.controller;

import com.codehub.common.CurrentUser;
import com.codehub.common.Result;
import com.codehub.model.entity.BlogCategory;
import com.codehub.service.BlogCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 博客分类 Controller
 */
@RestController
@RequestMapping("/blog/category")
public class BlogCategoryController {

    @Autowired
    private BlogCategoryService blogCategoryService;

    /**
     * 获取所有启用的分类
     */
    @GetMapping("/list")
    public Result<List<BlogCategory>> getCategoryList() {
        try {
            List<BlogCategory> list = blogCategoryService.getEnabledList();
            return Result.success(list);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(500, "获取分类列表失败: " + e.getMessage());
        }
    }
}