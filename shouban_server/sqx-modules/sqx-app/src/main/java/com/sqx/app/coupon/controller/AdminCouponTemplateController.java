package com.sqx.app.coupon.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.coupon.domain.bo.*;
import com.sqx.app.coupon.domain.vo.CouponTemplateVo;
import com.sqx.app.coupon.service.CouponTemplateService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "管理端-优惠券模板")
@RestController
@RequestMapping("/admin/coupon/template")
public class AdminCouponTemplateController {

    @Resource
    private CouponTemplateService couponTemplateService;

    @Operation(summary = "新增券模板")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated CouponTemplateSaveBo bo) {
        couponTemplateService.saveInfo(bo);
        return Result.success();
    }

    @Operation(summary = "分页查询")
    @PostMapping("page")
    public Result<IPage<CouponTemplateVo>> page(@RequestBody @Validated CouponTemplatePageBo bo) {
        return Result.success(couponTemplateService.pageInfo(bo));
    }

    @Operation(summary = "详情")
    @PostMapping("info")
    public Result<CouponTemplateVo> info(@RequestBody @Validated CouponTemplateInfoBo bo) {
        return Result.success(couponTemplateService.info(bo));
    }

    @Operation(summary = "更新")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated CouponTemplateUpdateBo bo) {
        couponTemplateService.updateInfo(bo);
        return Result.success();
    }

    @Operation(summary = "删除")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated CouponTemplateInfoBo bo) {
        couponTemplateService.delete(bo);
        return Result.success();
    }

    @Operation(summary = "启用/停用")
    @PostMapping("status")
    public Result<Void> status(@RequestBody @Validated CouponTemplateStatusBo bo) {
        couponTemplateService.updateStatus(bo);
        return Result.success();
    }
}
