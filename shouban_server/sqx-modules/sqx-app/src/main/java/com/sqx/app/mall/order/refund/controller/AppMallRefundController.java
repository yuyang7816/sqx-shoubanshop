package com.sqx.app.mall.order.refund.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.mall.order.refund.domain.bo.MallRefundApplyBo;
import com.sqx.app.mall.order.refund.domain.bo.MallRefundInfoBo;
import com.sqx.app.mall.order.refund.domain.bo.MallRefundPageBo;
import com.sqx.app.mall.order.refund.domain.vo.MallRefundVo;
import com.sqx.app.mall.order.refund.service.MallRefundService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "用户端-商城售后")
@RestController
@RequestMapping("/app/mall/order/refund")
public class AppMallRefundController {

    @Resource
    private MallRefundService mallRefundService;

    @Login
    @PostMapping("apply")
    @Operation(summary = "申请售后")
    public Result<MallRefundVo> apply(@RequestAttribute Long userId, @RequestBody @Validated MallRefundApplyBo bo) {
        return Result.success(mallRefundService.apply(userId, bo));
    }

    @Login
    @PostMapping("page")
    @Operation(summary = "售后列表（退货记录）")
    public Result<IPage<MallRefundVo>> page(@RequestAttribute Long userId, @RequestBody @Validated MallRefundPageBo bo) {
        return Result.success(mallRefundService.page(userId, bo));
    }

    @Login
    @PostMapping("info")
    @Operation(summary = "售后详情")
    public Result<MallRefundVo> info(@RequestAttribute Long userId, @RequestBody @Validated MallRefundInfoBo bo) {
        return Result.success(mallRefundService.info(userId, bo));
    }
}
