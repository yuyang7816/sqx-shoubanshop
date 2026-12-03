package com.sqx.app.mall.order.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.mall.order.domain.bo.MallOrderCreateBo;
import com.sqx.app.mall.order.domain.bo.MallOrderFreightPreviewBo;
import com.sqx.app.mall.order.domain.bo.MallOrderIdBo;
import com.sqx.app.mall.order.domain.bo.MallOrderPageBo;
import com.sqx.app.mall.order.domain.vo.MallOrderFreightPreviewVo;
import com.sqx.app.mall.order.domain.vo.MallOrderLogisticsVo;
import com.sqx.app.mall.order.domain.vo.MallOrderVo;
import com.sqx.app.mall.order.service.MallOrderLogisticsService;
import com.sqx.app.mall.order.service.MallOrderService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "用户端-商城订单")
@RestController
@RequestMapping("/app/mall/order")
public class AppMallOrderController {

    @Resource
    private MallOrderService mallOrderService;
    @Resource
    private MallOrderLogisticsService mallOrderLogisticsService;

    @Login
    @PostMapping("preview")
    @Operation(summary = "下单金额预览（含PLUS币抵扣）")
    public Result<MallOrderFreightPreviewVo> preview(@RequestAttribute Long userId,
                                                     @RequestBody @Validated MallOrderFreightPreviewBo bo) {
        return Result.success(mallOrderService.preview(userId, bo));
    }

    @Login
    @PostMapping("create")
    @Operation(summary = "创建订单")
    public Result<MallOrderVo> create(@RequestAttribute Long userId, @RequestBody @Validated MallOrderCreateBo bo) {
        return Result.success(mallOrderService.create(userId, bo));
    }

    @Login
    @PostMapping("page")
    @Operation(summary = "订单列表")
    public Result<IPage<MallOrderVo>> page(@RequestAttribute Long userId, @RequestBody @Validated MallOrderPageBo bo) {
        return Result.success(mallOrderService.page(userId, bo));
    }

    @Login
    @PostMapping("info")
    @Operation(summary = "订单详情")
    public Result<MallOrderVo> info(@RequestAttribute Long userId, @RequestBody @Validated MallOrderIdBo bo) {
        return Result.success(mallOrderService.info(userId, bo));
    }

    @Login
    @PostMapping("cancel")
    @Operation(summary = "取消订单")
    public Result<Void> cancel(@RequestAttribute Long userId, @RequestBody @Validated MallOrderIdBo bo) {
        mallOrderService.cancel(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("confirm")
    @Operation(summary = "确认收货")
    public Result<Void> confirm(@RequestAttribute Long userId, @RequestBody @Validated MallOrderIdBo bo) {
        mallOrderService.confirm(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("remind-ship")
    @Operation(summary = "提醒发货")
    public Result<Void> remindShip(@RequestAttribute Long userId, @RequestBody @Validated MallOrderIdBo bo) {
        mallOrderService.remindShip(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("logistics")
    @Operation(summary = "物流查询")
    public Result<MallOrderLogisticsVo> logistics(@RequestAttribute Long userId, @RequestBody @Validated MallOrderIdBo bo) {
        return Result.success(mallOrderLogisticsService.queryForUser(userId, bo));
    }
}
