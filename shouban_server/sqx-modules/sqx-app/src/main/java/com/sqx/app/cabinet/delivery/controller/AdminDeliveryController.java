package com.sqx.app.cabinet.delivery.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryApplyAdminPageBo;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryApplyInfoBo;
import com.sqx.app.cabinet.delivery.domain.bo.DeliveryApplyShipBo;
import com.sqx.app.cabinet.delivery.domain.vo.DeliveryApplyVo;
import com.sqx.app.cabinet.delivery.service.DeliveryService;
import com.sqx.app.mall.order.domain.vo.MallOrderLogisticsVo;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "管理端-赏袋发货")
@RestController
@RequestMapping("/admin/cabinet/delivery")
public class AdminDeliveryController {

    @Resource
    private DeliveryService deliveryService;

    @Operation(summary = "发货申请分页")
    @PostMapping("page")
    public Result<IPage<DeliveryApplyVo>> page(@RequestBody @Validated DeliveryApplyAdminPageBo bo) {
        return Result.success(deliveryService.adminPage(bo));
    }

    @Operation(summary = "发货申请详情")
    @PostMapping("info")
    public Result<DeliveryApplyVo> info(@RequestBody @Validated DeliveryApplyInfoBo bo) {
        return Result.success(deliveryService.adminInfo(bo));
    }

    @Operation(summary = "发货")
    @PostMapping("ship")
    public Result<Void> ship(@RequestBody @Validated DeliveryApplyShipBo bo) {
        deliveryService.ship(bo);
        return Result.success();
    }

    @Operation(summary = "物流查询")
    @PostMapping("logistics")
    public Result<MallOrderLogisticsVo> logistics(@RequestBody @Validated DeliveryApplyInfoBo bo) {
        return Result.success(deliveryService.adminLogistics(bo));
    }
}
