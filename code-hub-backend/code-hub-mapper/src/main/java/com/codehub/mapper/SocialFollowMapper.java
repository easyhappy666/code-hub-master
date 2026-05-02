package com.codehub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.codehub.model.entity.SocialFollow;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户关注 Mapper 接口
 */
@Mapper
public interface SocialFollowMapper extends BaseMapper<SocialFollow> {
}