package com.sqx.app.prize.plus.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.prize.plus.domain.bo.*;
import com.sqx.app.prize.plus.domain.vo.PrizePlusDrawTierVo;
import com.sqx.app.prize.plus.domain.vo.PrizePlusItemVo;
import com.sqx.app.prize.plus.domain.vo.PrizePlusPackVo;
import com.sqx.app.prize.plus.service.PlusPrizeService;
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

@Tag(name = "管理端-PLUS赏套系")
@RestController
@RequestMapping("/admin/prize/plus")
public class AdminPlusPrizeController {

    @Resource
    private PlusPrizeService plusPrizeService;

    @Operation(summary = "新增套系")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated PrizePlusPackSaveBo bo) {
        plusPrizeService.savePack(bo);
        return Result.success();
    }

    @Operation(summary = "更新套系")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated PrizePlusPackUpdateBo bo) {
        plusPrizeService.updatePack(bo);
        return Result.success();
    }

    @Operation(summary = "套系分页")
    @PostMapping("page")
    public Result<IPage<PrizePlusPackVo>> page(@RequestBody @Validated PrizePlusPageBo bo) {
        return Result.success(plusPrizeService.adminPage(bo));
    }

    @Operation(summary = "套系详情（含奖品池）")
    @PostMapping("info")
    public Result<PrizePlusPackVo> info(@RequestBody @Validated PrizePlusInfoBo bo) {
        return Result.success(plusPrizeService.adminInfo(bo));
    }

    @Operation(summary = "删除套系")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated PrizePlusInfoBo bo) {
        plusPrizeService.deletePack(bo);
        return Result.success();
    }

    @Operation(summary = "上下架")
    @PostMapping("shelf")
    public Result<Void> shelf(@RequestBody @Validated PrizePlusPackShelfBo bo) {
        plusPrizeService.updatePackShelf(bo);
        return Result.success();
    }

    @Operation(summary = "新增奖品")
    @PostMapping("item/save")
    public Result<Void> saveItem(@RequestBody @Validated PrizePlusItemSaveBo bo) {
        plusPrizeService.saveItem(bo);
        return Result.success();
    }

    @Operation(summary = "更新奖品")
    @PostMapping("item/update")
    public Result<Void> updateItem(@RequestBody @Validated PrizePlusItemUpdateBo bo) {
        plusPrizeService.updateItem(bo);
        return Result.success();
    }

    @Operation(summary = "删除奖品")
    @PostMapping("item/delete")
    public Result<Void> deleteItem(@RequestBody @Validated PrizePlusItemInfoBo bo) {
        plusPrizeService.deleteItem(bo);
        return Result.success();
    }

    @Operation(summary = "奖品池列表")
    @PostMapping("item/list")
    public Result<List<PrizePlusItemVo>> listItems(@RequestBody @Validated PrizePlusItemListBo bo) {
        return Result.success(plusPrizeService.listItems(bo));
    }

    @Operation(summary = "批量配置概率")
    @PostMapping("item/probability")
    public Result<Void> saveProbability(@RequestBody @Validated PrizePlusProbabilitySaveBo bo) {
        plusPrizeService.saveProbability(bo);
        return Result.success();
    }

    @Operation(summary = "抽数档位列表")
    @PostMapping("drawTier/list")
    public Result<List<PrizePlusDrawTierVo>> listDrawTiers(@RequestBody @Validated PrizePlusDrawTierListBo bo) {
        return Result.success(plusPrizeService.listDrawTiers(bo));
    }

    @Operation(summary = "新增抽数档位")
    @PostMapping("drawTier/save")
    public Result<Void> saveDrawTier(@RequestBody @Validated PrizePlusDrawTierSaveBo bo) {
        plusPrizeService.saveDrawTier(bo);
        return Result.success();
    }

    @Operation(summary = "更新抽数档位")
    @PostMapping("drawTier/update")
    public Result<Void> updateDrawTier(@RequestBody @Validated PrizePlusDrawTierUpdateBo bo) {
        plusPrizeService.updateDrawTier(bo);
        return Result.success();
    }

    @Operation(summary = "删除抽数档位")
    @PostMapping("drawTier/delete")
    public Result<Void> deleteDrawTier(@RequestBody @Validated PrizePlusDrawTierDeleteBo bo) {
        plusPrizeService.deleteDrawTier(bo);
        return Result.success();
    }
}
