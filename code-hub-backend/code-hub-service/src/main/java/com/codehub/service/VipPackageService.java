package com.codehub.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.codehub.model.entity.VipPackage;

import java.util.List;

/**
 * VIP套餐服务接口
 */
public interface VipPackageService extends IService<VipPackage> {

    /**
     * 获取启用的VIP套餐列表
     */
    List<VipPackage> getEnabledPackages();

    /**
     * 获取套餐详情
     */
    VipPackage getPackageById(Long id);
}