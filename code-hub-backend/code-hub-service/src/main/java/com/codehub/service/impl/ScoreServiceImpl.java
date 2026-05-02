package com.codehub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.codehub.mapper.ScoreRecordMapper;
import com.codehub.mapper.SysUserMapper;
import com.codehub.model.entity.ScoreRecord;
import com.codehub.model.entity.SysUser;
import com.codehub.service.ScoreService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * 积分服务实现类
 */
@Service
public class ScoreServiceImpl extends ServiceImpl<ScoreRecordMapper, ScoreRecord> implements ScoreService {

    private final SysUserMapper sysUserMapper;

    public ScoreServiceImpl(SysUserMapper sysUserMapper) {
        this.sysUserMapper = sysUserMapper;
    }

    @Override
    public Integer getUserScore(Long userId) {
        SysUser user = sysUserMapper.selectById(userId);
        return user != null ? (user.getScore() != null ? user.getScore() : 0) : 0;
    }

    @Override
    public List<ScoreRecord> getUserScoreRecords(Long userId, Integer type, Integer page, Integer size) {
        Page<ScoreRecord> p = new Page<>(page, size);
        LambdaQueryWrapper<ScoreRecord> wrapper = new LambdaQueryWrapper<ScoreRecord>()
                .eq(ScoreRecord::getUserId, userId);
        if (type != null) {
            wrapper.eq(ScoreRecord::getType, type);
        }
        wrapper.orderByDesc(ScoreRecord::getCreatedAt);
        return page(p, wrapper).getRecords();
    }

    @Override
    @Transactional
    public void addScore(Long userId, Integer score, String reason, String refType, Long refId) {
        // 更新用户积分
        SysUser user = sysUserMapper.selectById(userId);
        if (user != null) {
            int newScore = (user.getScore() != null ? user.getScore() : 0) + score;
            user.setScore(newScore);
            sysUserMapper.updateById(user);
        }
        // 记录积分变动
        ScoreRecord record = new ScoreRecord();
        record.setUserId(userId);
        record.setType(1); // 获得
        record.setScore(score);
        record.setReason(reason);
        record.setRefType(refType);
        record.setRefId(refId);
        save(record);
    }

    @Override
    @Transactional
    public boolean consumeScore(Long userId, Integer score, String reason, String refType, Long refId) {
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) return false;
        int currentScore = user.getScore() != null ? user.getScore() : 0;
        if (currentScore < score) return false;
        // 扣减积分
        user.setScore(currentScore - score);
        sysUserMapper.updateById(user);
        // 记录积分变动
        ScoreRecord record = new ScoreRecord();
        record.setUserId(userId);
        record.setType(2); // 消费
        record.setScore(score);
        record.setReason(reason);
        record.setRefType(refType);
        record.setRefId(refId);
        save(record);
        return true;
    }

    @Override
    @Transactional
    public void signInScore(Long userId) {
        // 检查今天是否已签到
        LocalDateTime todayStart = LocalDateTime.of(LocalDateTime.now().toLocalDate(), LocalTime.MIN);
        long count = count(new LambdaQueryWrapper<ScoreRecord>()
                .eq(ScoreRecord::getUserId, userId)
                .eq(ScoreRecord::getReason, "每日签到")
                .ge(ScoreRecord::getCreatedAt, todayStart));
        if (count > 0) return; // 已签到

        // 检查是否是VIP（双倍/三倍积分）
        SysUser user = sysUserMapper.selectById(userId);
        int score = 10; // 基础签到积分
        if (user != null && user.getIsVip() != null && user.getIsVip() == 1) {
            if (user.getVipExpireTime() != null && user.getVipExpireTime().isAfter(LocalDateTime.now())) {
                // 年度VIP三倍，普通VIP双倍
                score = 30;
            } else {
                score = 20;
            }
        }
        addScore(userId, score, "每日签到", "sign_in", null);
    }
}