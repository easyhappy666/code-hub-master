package com.codehub.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.codehub.model.entity.ScoreRecord;

import java.util.List;

/**
 * 积分服务接口
 */
public interface ScoreService extends IService<ScoreRecord> {

    /**
     * 获取用户积分
     */
    Integer getUserScore(Long userId);

    /**
     * 获取积分记录
     */
    List<ScoreRecord> getUserScoreRecords(Long userId, Integer type, Integer page, Integer size);

    /**
     * 增加积分
     */
    void addScore(Long userId, Integer score, String reason, String refType, Long refId);

    /**
     * 消费积分（返回是否成功）
     */
    boolean consumeScore(Long userId, Integer score, String reason, String refType, Long refId);

    /**
     * 积分规则：签到
     */
    void signInScore(Long userId);
}