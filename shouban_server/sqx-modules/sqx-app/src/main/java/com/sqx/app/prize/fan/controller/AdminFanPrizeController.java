package com.sqx.app.prize.fan.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.prize.fan.domain.bo.*;
import com.sqx.app.prize.fan.domain.vo.PrizeFanBoxVo;
import com.sqx.app.prize.fan.domain.vo.PrizeFanDrawTierVo;
import com.sqx.app.prize.fan.domain.vo.PrizeFanItemVo;
import com.sqx.app.prize.fan.domain.vo.PrizeFanPackVo;
import com.sqx.app.prize.fan.service.FanPrizeService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "管理端-一番赏套系")
@RestController
@RequestMapping("/admin/prize/fan")
public class AdminFanPrizeController {

    @Resource
    private FanPrizeService fanPrizeService;

    @Operation(summary = "新增套系")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated PrizeFanPackSaveBo bo) {
        fanPrizeService.savePack(bo);
        return Result.success();
    }

    @Operation(summary = "更新套系")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated PrizeFanPackUpdateBo bo) {
        fanPrizeService.updatePack(bo);
        return Result.success();
    }

    @Operation(summary = "套系分页")
    @PostMapping("page")
    public Result<IPage<PrizeFanPackVo>> page(@RequestBody @Validated PrizeFanPageBo bo) {
        return Result.success(fanPrizeService.adminPage(bo));
    }

    @Operation(summary = "套系详情（含箱列表）")
    @PostMapping("info")
    public Result<PrizeFanPackVo> info(@RequestBody @Validated PrizeFanInfoBo bo) {
        return Result.success(fanPrizeService.adminInfo(bo));
    }

    @Operation(summary = "删除套系")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated PrizeFanInfoBo bo) {
        fanPrizeService.deletePack(bo);
        return Result.success();
    }

    @Operation(summary = "上下架")
    @PostMapping("shelf")
    public Result<Void> shelf(@RequestBody @Validated PrizeFanPackShelfBo bo) {
        fanPrizeService.updatePackShelf(bo);
        return Result.success();
    }

    @Operation(summary = "箱列表")
    @PostMapping("box/list")
    public Result<List<PrizeFanBoxVo>> boxList(@RequestBody @Validated PrizeFanBoxListBo bo) {
        return Result.success(fanPrizeService.adminBoxList(bo));
    }

    @Operation(summary = "箱详情（含奖品库存）")
    @PostMapping("box/info")
    public Result<PrizeFanBoxVo> boxInfo(@RequestBody @Validated PrizeFanBoxInfoBo bo) {
        return Result.success(fanPrizeService.adminBoxInfo(bo));
    }

    @Operation(summary = "新增箱")
    @PostMapping("box/save")
    public Result<Void> saveBox(@RequestBody @Validated PrizeFanBoxSaveBo bo) {
        fanPrizeService.saveBox(bo);
        return Result.success();
    }

    @Operation(summary = "更新箱封面")
    @PostMapping("box/update")
    public Result<Void> updateBox(@RequestBody @Validated PrizeFanBoxUpdateBo bo) {
        fanPrizeService.updateBox(bo);
        return Result.success();
    }

    @Operation(summary = "删除箱")
    @PostMapping("box/delete")
    public Result<Void> deleteBox(@RequestBody @Validated PrizeFanBoxDeleteBo bo) {
        fanPrizeService.deleteBox(bo);
        return Result.success();
    }

    @Operation(summary = "箱启用开关")
    @PostMapping("box/enabled")
    public Result<Void> updateBoxEnabled(@RequestBody @Validated PrizeFanBoxEnabledBo bo) {
        fanPrizeService.updateBoxEnabled(bo);
        return Result.success();
    }

    @Operation(summary = "抽数档位列表")
    @PostMapping("drawTier/list")
    public Result<List<PrizeFanDrawTierVo>> listDrawTiers(@RequestBody @Validated PrizeFanDrawTierListBo bo) {
        return Result.success(fanPrizeService.listDrawTiers(bo));
    }

    @Operation(summary = "新增抽数档位")
    @PostMapping("drawTier/save")
    public Result<Void> saveDrawTier(@RequestBody @Validated PrizeFanDrawTierSaveBo bo) {
        fanPrizeService.saveDrawTier(bo);
        return Result.success();
    }

    @Operation(summary = "更新抽数档位")
    @PostMapping("drawTier/update")
    public Result<Void> updateDrawTier(@RequestBody @Validated PrizeFanDrawTierUpdateBo bo) {
        fanPrizeService.updateDrawTier(bo);
        return Result.success();
    }

    @Operation(summary = "删除抽数档位")
    @PostMapping("drawTier/delete")
    public Result<Void> deleteDrawTier(@RequestBody @Validated PrizeFanDrawTierDeleteBo bo) {
        fanPrizeService.deleteDrawTier(bo);
        return Result.success();
    }

    @Operation(summary = "新增箱内奖品")
    @PostMapping("item/save")
    public Result<Void> saveItem(@RequestBody @Validated PrizeFanItemSaveBo bo) {
        fanPrizeService.saveItem(bo);
        return Result.success();
    }

    @Operation(summary = "更新箱内奖品")
    @PostMapping("item/update")
    public Result<Void> updateItem(@RequestBody @Validated PrizeFanItemUpdateBo bo) {
        fanPrizeService.updateItem(bo);
        return Result.success();
    }

    @Operation(summary = "删除箱内奖品")
    @PostMapping("item/delete")
    public Result<Void> deleteItem(@RequestBody @Validated PrizeFanItemInfoBo bo) {
        fanPrizeService.deleteItem(bo);
        return Result.success();
    }

    @Operation(summary = "箱内奖品列表")
    @PostMapping("item/list")
    public Result<List<PrizeFanItemVo>> listItems(@RequestBody @Validated PrizeFanItemListBo bo) {
        return Result.success(fanPrizeService.listItems(bo));
    }
}
