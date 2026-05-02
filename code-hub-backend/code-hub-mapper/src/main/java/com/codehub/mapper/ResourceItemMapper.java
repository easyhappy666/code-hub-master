package com.codehub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.codehub.model.entity.ResourceItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 资源条目 Mapper 接口
 *
 * @author Code Hub Team
 */
@Mapper
public interface ResourceItemMapper extends BaseMapper<ResourceItem> {
}
