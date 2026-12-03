package com.sqx.app.prize.draw.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.prize.draw.domain.bo.DrawConfirmChoiceBo;
import com.sqx.app.prize.draw.domain.bo.DrawOrderCreateBo;
import com.sqx.app.prize.draw.domain.bo.DrawOrderInfoBo;
import com.sqx.app.prize.draw.domain.vo.DrawOrderPreviewVo;
import com.sqx.app.prize.draw.domain.vo.DrawOrderVo;
import com.sqx.app.prize.draw.domain.vo.DrawResultVo;
import com.sqx.app.prize.draw.service.DrawOrderService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "用户端-抽奖订单")
@RestController
@RequestMapping("/app/prize/draw")
public class AppDrawOrderController {

    @Resource
    private DrawOrderService drawOrderService;

    @Login
    @PostMapping("create")
    @Operation(summary = "创建抽奖订单")
    public Result<DrawOrderVo> create(@RequestAttribute Long userId,
                                        @RequestBody @Validated DrawOrderCreateBo bo) {
        return Result.success(drawOrderService.create(userId, bo));
    }

    @Login
    @PostMapping("preview")
    @Operation(summary = "抽奖订单 PLUS 币抵扣预览")
    public Result<DrawOrderPreviewVo> preview(@RequestAttribute Long userId,
                                              @RequestBody @Validated DrawOrderCreateBo bo) {
        return Result.success(drawOrderService.preview(userId, bo));
    }

    @Login
    @PostMapping("info")
    @Operation(summary = "抽奖订单详情")
    public Result<DrawOrderVo> info(@RequestAttribute Long userId,
                                    @RequestBody @Validated DrawOrderInfoBo bo) {
        return Result.success(drawOrderService.info(userId, bo));
    }

    @Login
    @PostMapping("result")
    @Operation(summary = "查询抽奖结果（已开奖订单）")
    public Result<DrawOrderVo> result(@RequestAttribute Long userId,
                                    @RequestBody @Validated DrawOrderInfoBo bo) {
        return Result.success(drawOrderService.result(userId, bo));
    }

    @Login
    @PostMapping("confirmChoice")
    @Operation(summary = "重复赏品二选一")
    public Result<Void> confirmChoice(@RequestAttribute Long userId,
                                        @RequestBody @Validated DrawConfirmChoiceBo bo) {
        drawOrderService.confirmChoice(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("pendingDuplicates")
    @Operation(summary = "待处理重复赏品列表")
    public Result<List<DrawResultVo>> pendingDuplicates(@RequestAttribute Long userId) {
        return Result.success(drawOrderService.listPendingDuplicates(userId));
    }
}
