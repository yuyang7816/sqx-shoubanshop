package com.sqx.app.mall.order.refund.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.mall.order.refund.domain.bo.MallRefundAdminPageBo;
import com.sqx.app.mall.order.refund.domain.bo.MallRefundAuditBo;
import com.sqx.app.mall.order.refund.domain.bo.MallRefundInfoBo;
import com.sqx.app.mall.order.refund.domain.vo.MallRefundVo;
import com.sqx.app.mall.order.refund.service.MallRefundService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "管理端-商城售后")
@RestController
@RequestMapping("/admin/mall/order/refund")
public class AdminMallRefundController {

    @Resource
    private MallRefundService mallRefundService;

    @Operation(summary = "售后分页")
    @PostMapping("page")
    public Result<IPage<MallRefundVo>> page(@RequestBody @Validated MallRefundAdminPageBo bo) {
        return Result.success(mallRefundService.adminPage(bo));
    }

    @Operation(summary = "售后详情")
    @PostMapping("info")
    public Result<MallRefundVo> info(@RequestBody @Validated MallRefundInfoBo bo) {
        return Result.success(mallRefundService.adminInfo(bo));
    }

    @Operation(summary = "审核售后")
    @PostMapping("audit")
    public Result<Void> audit(@RequestBody @Validated MallRefundAuditBo bo) {
        mallRefundService.audit(bo);
        return Result.success();
    }
}
