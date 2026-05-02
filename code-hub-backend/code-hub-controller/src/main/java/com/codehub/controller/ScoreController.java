package com.codehub.controller;

import com.codehub.common.CurrentUser;
import com.codehub.common.Result;
import com.codehub.model.entity.ScoreRecord;
import com.codehub.service.ScoreService;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 积分控制器
 */
@RestController
@RequestMapping("/score")
public class ScoreController {

    private final ScoreService scoreService;

    public ScoreController(ScoreService scoreService) {
        this.scoreService = scoreService;
    }

    /**
     * 获取当前用户积分
     */
    @GetMapping("/current")
    public Result<Map<String, Object>> getCurrentScore(@CurrentUser Map<String, Object> user) {
        if (user == null) return Result.error("请先登录");
        Long userId = Long.valueOf(user.get("id").toString());
        Integer score = scoreService.getUserScore(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("score", score);
        return Result.success(result);
    }

    /**
     * 获取积分记录
     */
    @GetMapping("/records")
    public Result<Map<String, Object>> getScoreRecords(
            @CurrentUser Map<String, Object> user,
            @RequestParam(required = false) Integer type,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        if (user == null) return Result.error("请先登录");
        Long userId = Long.valueOf(user.get("id").toString());
        List<ScoreRecord> records = scoreService.getUserScoreRecords(userId, type, page, size);
        Map<String, Object> result = new HashMap<>();
        result.put("list", records);
        result.put("total", records.size());
        return Result.success(result);
    }

    /**
     * 签到
     */
    @PostMapping("/signin")
    public Result<Map<String, Object>> signIn(@CurrentUser Map<String, Object> user) {
        if (user == null) return Result.error("请先登录");
        Long userId = Long.valueOf(user.get("id").toString());
        scoreService.signInScore(userId);
        Integer newScore = scoreService.getUserScore(userId);
        Map<String, Object> result = new HashMap<>();
        result.put("score", newScore);
        result.put("message", "签到成功！");
        return Result.success(result);
    }
}