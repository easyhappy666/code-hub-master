package com.codehub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.codehub.model.entity.QaQuestionLike;
import org.apache.ibatis.annotations.Mapper;

/**
 * 问答问题点赞 Mapper 接口
 */
@Mapper
public interface QaQuestionLikeMapper extends BaseMapper<QaQuestionLike> {
}
