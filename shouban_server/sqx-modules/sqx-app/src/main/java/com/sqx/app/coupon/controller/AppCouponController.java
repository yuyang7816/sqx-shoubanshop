package com.sqx.app.coupon.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.coupon.domain.bo.CouponListBo;
import com.sqx.app.coupon.domain.bo.CouponReceiveBo;
import com.sqx.app.coupon.domain.bo.CouponUsableBo;
import com.sqx.app.coupon.domain.vo.CouponTemplateVo;
import com.sqx.app.coupon.domain.vo.UserCouponVo;
import com.sqx.app.coupon.service.CouponService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "用户端-优惠券")
@RestController
@RequestMapping("/app/coupon")
public class AppCouponController {

    @Resource
    private CouponService couponService;

    @Login
    @PostMapping("templates")
    @Operation(summary = "可领取优惠券模板")
    public Result<List<CouponTemplateVo>> templates(@RequestAttribute Long userId) {
        return Result.success(couponService.listReceivableTemplates(userId));
    }

    @Login
    @PostMapping("list")
    @Operation(summary = "我的优惠券")
    public Result<List<UserCouponVo>> list(@RequestAttribute Long userId, @RequestBody(required = false) CouponListBo bo) {
        Integer status = bo == null ? null : bo.getStatus();
        return Result.success(couponService.listVoByUser(userId, status));
    }

    @Login
    @PostMapping("usable")
    @Operation(summary = "可用券列表")
    public Result<List<UserCouponVo>> usable(@RequestAttribute Long userId, @RequestBody(required = false) CouponUsableBo bo) {
        return Result.success(couponService.listUsableVo(userId, bo == null ? null : bo.getGoodsAmount()));
    }

    @Login
    @PostMapping("receive")
    @Operation(summary = "领取优惠券")
    public Result<Void> receive(@RequestAttribute Long userId, @RequestBody @Validated CouponReceiveBo bo) {
        couponService.receive(userId, bo.getTemplateId());
        return Result.success();
    }

    @Login
    @PostMapping("count")
    @Operation(summary = "可用券数量")
    public Result<Map<String, Long>> count(@RequestAttribute Long userId) {
        Map<String, Long> map = new HashMap<>();
        map.put("count", couponService.countUsable(userId));
        return Result.success(map);
    }
}
