package com.codehub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.codehub.model.entity.Report;
import org.apache.ibatis.annotations.Mapper;

/**
 * 内容举报 Mapper
 */
@Mapper
public interface ReportMapper extends BaseMapper<Report> {
}