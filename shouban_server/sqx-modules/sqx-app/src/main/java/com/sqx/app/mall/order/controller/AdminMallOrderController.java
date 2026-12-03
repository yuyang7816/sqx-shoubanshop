package com.sqx.app.mall.order.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.mall.order.domain.bo.MallOrderAdminPageBo;
import com.sqx.app.mall.order.domain.bo.MallOrderIdBo;
import com.sqx.app.mall.order.domain.bo.MallOrderShipBo;
import com.sqx.app.mall.order.domain.vo.MallOrderLogisticsVo;
import com.sqx.app.mall.order.domain.vo.MallOrderVo;
import com.sqx.app.mall.order.service.MallOrderLogisticsService;
import com.sqx.app.mall.order.service.MallOrderService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "管理端-商城订单")
@RestController
@RequestMapping("/admin/mall/order")
public class AdminMallOrderController {

    @Resource
    private MallOrderService mallOrderService;
    @Resource
    private MallOrderLogisticsService mallOrderLogisticsService;

    @Operation(summary = "订单分页")
    @PostMapping("page")
    public Result<IPage<MallOrderVo>> page(@RequestBody @Validated MallOrderAdminPageBo bo) {
        return Result.success(mallOrderService.adminPage(bo));
    }

    @Operation(summary = "订单详情")
    @PostMapping("info")
    public Result<MallOrderVo> info(@RequestBody @Validated MallOrderIdBo bo) {
        return Result.success(mallOrderService.adminInfo(bo));
    }

    @Operation(summary = "发货")
    @PostMapping("ship")
    public Result<Void> ship(@RequestBody @Validated MallOrderShipBo bo) {
        mallOrderService.ship(bo);
        return Result.success();
    }

    @Operation(summary = "物流查询")
    @PostMapping("logistics")
    public Result<MallOrderLogisticsVo> logistics(@RequestBody @Validated MallOrderIdBo bo) {
        return Result.success(mallOrderLogisticsService.queryForAdmin(bo));
    }
}
