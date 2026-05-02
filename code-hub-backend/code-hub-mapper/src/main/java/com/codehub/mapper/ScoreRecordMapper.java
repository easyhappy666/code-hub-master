package com.codehub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.codehub.model.entity.ScoreRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 积分记录 Mapper
 */
@Mapper
public interface ScoreRecordMapper extends BaseMapper<ScoreRecord> {
}