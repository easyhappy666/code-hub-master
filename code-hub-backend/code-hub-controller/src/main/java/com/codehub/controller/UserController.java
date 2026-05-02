package com.codehub.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.codehub.common.CurrentUser;
import com.codehub.common.Result;
import com.codehub.mapper.BlogArticleMapper;
import com.codehub.mapper.ResourceItemMapper;
import com.codehub.mapper.SysUserMapper;
import com.codehub.mapper.SocialFollowMapper;
import com.codehub.model.entity.BlogArticle;
import com.codehub.model.entity.ResourceItem;
import com.codehub.model.entity.SysUser;
import com.codehub.model.entity.SocialFollow;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户个人中心控制器
 */
@RestController
@RequestMapping("/user")
public class UserController {

    private final SysUserMapper sysUserMapper;
    private final ResourceItemMapper resourceItemMapper;
    private final BlogArticleMapper blogArticleMapper;
    private final SocialFollowMapper socialFollowMapper;

    public UserController(SysUserMapper sysUserMapper, ResourceItemMapper resourceItemMapper,
                          BlogArticleMapper blogArticleMapper, SocialFollowMapper socialFollowMapper) {
        this.sysUserMapper = sysUserMapper;
        this.resourceItemMapper = resourceItemMapper;
        this.blogArticleMapper = blogArticleMapper;
        this.socialFollowMapper = socialFollowMapper;
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/profile")
    public Result<Map<String, Object>> getProfile(@CurrentUser Map<String, Object> user) {
        if (user == null) return Result.error("请先登录");
        Long userId = Long.valueOf(user.get("id").toString());
        
        SysUser sysUser = sysUserMapper.selectById(userId);
        if (sysUser == null) return Result.error("用户不存在");
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", sysUser.getId());
        result.put("username", sysUser.getUsername());
        result.put("email", sysUser.getEmail());
        result.put("avatar", sysUser.getAvatar());
        result.put("nickname", sysUser.getNickname());
        result.put("bio", sysUser.getBio());
        result.put("skills", sysUser.getSkills());
        result.put("isVip", sysUser.getIsVip());
        result.put("score", sysUser.getScore());
        
        return Result.success(result);
    }

    /**
     * 更新个人资料
     */
    @PutMapping("/profile")
    @Transactional
    public Result<Void> updateProfile(
            @CurrentUser Map<String, Object> currentUser,
            @RequestBody Map<String, String> profile) {
        if (currentUser == null) return Result.error("请先登录");
        Long userId = Long.valueOf(currentUser.get("id").toString());
        
        SysUser sysUser = sysUserMapper.selectById(userId);
        if (sysUser == null) return Result.error("用户不存在");
        
        // 更新字段
        if (profile.containsKey("nickname")) {
            sysUser.setNickname(profile.get("nickname"));
        }
        if (profile.containsKey("bio")) {
            sysUser.setBio(profile.get("bio"));
        }
        if (profile.containsKey("skills")) {
            sysUser.setSkills(profile.get("skills"));
        }
        if (profile.containsKey("email")) {
            sysUser.setEmail(profile.get("email"));
        }
        if (profile.containsKey("avatar")) {
            sysUser.setAvatar(profile.get("avatar"));
        }
        
        sysUserMapper.updateById(sysUser);
        return Result.success(null);
    }

    /**
     * 获取用户统计数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getUserStats(@CurrentUser Map<String, Object> user) {
        if (user == null) return Result.error("请先登录");
        Long userId = Long.valueOf(user.get("id").toString());
        
        // 统计资源数量
        long resourceCount = resourceItemMapper.selectCount(
                new LambdaQueryWrapper<ResourceItem>().eq(ResourceItem::getUserId, userId));
        
        // 统计文章数量
        long articleCount = blogArticleMapper.selectCount(
                new LambdaQueryWrapper<BlogArticle>().eq(BlogArticle::getUserId, userId));
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("resources", resourceCount);
        stats.put("articles", articleCount);

        return Result.success(stats);
    }

    /**
     * 获取公开用户信息（无需登录）
     */
    @GetMapping("/public/{userId}")
    public Result<Map<String, Object>> getPublicUserInfo(@PathVariable Long userId) {
        SysUser sysUser = sysUserMapper.selectById(userId);
        if (sysUser == null) return Result.error("用户不存在");

        // 统计资源数、文章数、粉丝数、关注数
        long resourceCount = resourceItemMapper.selectCount(
                new LambdaQueryWrapper<ResourceItem>().eq(ResourceItem::getUserId, userId));
        long articleCount = blogArticleMapper.selectCount(
                new LambdaQueryWrapper<BlogArticle>().eq(BlogArticle::getUserId, userId));
        long followers = socialFollowMapper.selectCount(
                new LambdaQueryWrapper<SocialFollow>().eq(SocialFollow::getFollowUserId, userId));
        long following = socialFollowMapper.selectCount(
                new LambdaQueryWrapper<SocialFollow>().eq(SocialFollow::getUserId, userId));

        Map<String, Object> result = new HashMap<>();
        result.put("id", sysUser.getId());
        result.put("username", sysUser.getUsername());
        result.put("nickname", sysUser.getNickname());
        result.put("avatar", sysUser.getAvatar());
        result.put("bio", sysUser.getBio());
        result.put("resources", resourceCount);
        result.put("articles", articleCount);
        result.put("followers", followers);
        result.put("following", following);

        return Result.success(result);
    }
}