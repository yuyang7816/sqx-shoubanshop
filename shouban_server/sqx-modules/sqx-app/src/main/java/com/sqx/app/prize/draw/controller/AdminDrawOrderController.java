package com.sqx.app.prize.draw.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.prize.draw.domain.bo.DrawOrderAdminInfoBo;
import com.sqx.app.prize.draw.domain.bo.DrawOrderAdminPageBo;
import com.sqx.app.prize.draw.domain.vo.DrawOrderAdminVo;
import com.sqx.app.prize.draw.service.DrawOrderService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "管理端-抽奖订单")
@RestController
@RequestMapping("/admin/prize/draw")
public class AdminDrawOrderController {

    @Resource
    private DrawOrderService drawOrderService;

    @Operation(summary = "抽奖订单分页")
    @PostMapping("page")
    public Result<IPage<DrawOrderAdminVo>> page(@RequestBody @Validated DrawOrderAdminPageBo bo) {
        return Result.success(drawOrderService.adminPage(bo));
    }

    @Operation(summary = "抽奖订单详情")
    @PostMapping("info")
    public Result<DrawOrderAdminVo> info(@RequestBody @Validated DrawOrderAdminInfoBo bo) {
        return Result.success(drawOrderService.adminInfo(bo));
    }
}
