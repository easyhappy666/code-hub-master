package com.codehub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.codehub.mapper.VipPackageMapper;
import com.codehub.model.entity.VipPackage;
import com.codehub.service.VipPackageService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * VIP套餐服务实现类
 */
@Service
public class VipPackageServiceImpl extends ServiceImpl<VipPackageMapper, VipPackage> implements VipPackageService {

    @Override
    public List<VipPackage> getEnabledPackages() {
        return list(new LambdaQueryWrapper<VipPackage>()
                .eq(VipPackage::getStatus, 1)
                .orderByAsc(VipPackage::getSortOrder));
    }

    @Override
    public VipPackage getPackageById(Long id) {
        return getById(id);
    }
}