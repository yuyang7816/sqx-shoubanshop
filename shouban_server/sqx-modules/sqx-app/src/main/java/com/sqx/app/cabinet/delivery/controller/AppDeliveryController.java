package com.sqx.app.cabinet.delivery.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryApplyBo;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryApplyInfoBo;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryApplyPageBo;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryPayFreightBo;
import com.sqx.app.cabinet.delivery.domain.vo.DeliveryApplyVo;
import com.sqx.app.cabinet.delivery.domain.vo.DeliveryPayFreightVo;
import com.sqx.app.cabinet.delivery.service.DeliveryService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "用户端-赏袋发货")
@RestController
@RequestMapping("/app/cabinet/delivery")
public class AppDeliveryController {

    @Resource
    private DeliveryService deliveryService;

    @Login
    @PostMapping("apply")
    @Operation(summary = "申请发货")
    public Result<DeliveryApplyVo> apply(@RequestAttribute Long userId,
                                         @RequestBody @Validated DeliveryApplyBo bo) {
        return Result.success(deliveryService.apply(userId, bo));
    }

    @Login
    @PostMapping("page")
    @Operation(summary = "发货记录")
    public Result<IPage<DeliveryApplyVo>> page(@RequestAttribute Long userId,
                                               @RequestBody @Validated DeliveryApplyPageBo bo) {
        return Result.success(deliveryService.page(userId, bo));
    }

    @Login
    @PostMapping("info")
    @Operation(summary = "发货详情")
    public Result<DeliveryApplyVo> info(@RequestAttribute Long userId,
                                        @RequestBody @Validated DeliveryApplyInfoBo bo) {
        return Result.success(deliveryService.info(userId, bo));
    }

    @Login
    @PostMapping("freightPreview")
    @Operation(summary = "运费PLUS币抵扣预览")
    public Result<DeliveryPayFreightVo> freightPreview(@RequestAttribute Long userId,
                                                       @RequestBody @Validated DeliveryPayFreightBo bo) {
        return Result.success(deliveryService.freightPreview(userId, bo));
    }

    @Login
    @PostMapping("payFreight")
    @Operation(summary = "获取运费支付信息")
    public Result<DeliveryPayFreightVo> payFreight(@RequestAttribute Long userId,
                                                   @RequestBody @Validated DeliveryPayFreightBo bo) {
        return Result.success(deliveryService.payFreight(userId, bo));
    }

    @Login
    @PostMapping("cancel")
    @Operation(summary = "取消发货申请")
    public Result<Void> cancel(@RequestAttribute Long userId,
                               @RequestBody @Validated DeliveryApplyInfoBo bo) {
        deliveryService.cancel(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("logistics")
    @Operation(summary = "物流查询")
    public Result<com.sqx.app.mall.order.domain.vo.MallOrderLogisticsVo> logistics(@RequestAttribute Long userId,
                                                                                   @RequestBody @Validated DeliveryApplyInfoBo bo) {
        return Result.success(deliveryService.logistics(userId, bo));
    }
}
