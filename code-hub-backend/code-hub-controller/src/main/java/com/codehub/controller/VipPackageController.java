package com.codehub.controller;

import com.codehub.common.Result;
import com.codehub.model.entity.VipPackage;
import com.codehub.service.VipPackageService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * VIP套餐控制器
 */
@RestController
@RequestMapping("/vip/package")
public class VipPackageController {

    private final VipPackageService vipPackageService;

    public VipPackageController(VipPackageService vipPackageService) {
        this.vipPackageService = vipPackageService;
    }

    /**
     * 获取VIP套餐列表
     */
    @GetMapping("/list")
    public Result<List<VipPackage>> getPackageList() {
        List<VipPackage> packages = vipPackageService.getEnabledPackages();
        return Result.success(packages);
    }

    /**
     * 获取套餐详情
     */
    @GetMapping("/{id}")
    public Result<VipPackage> getPackageDetail(@PathVariable Long id) {
        VipPackage pkg = vipPackageService.getPackageById(id);
        return pkg != null ? Result.success(pkg) : Result.error("套餐不存在");
    }
}