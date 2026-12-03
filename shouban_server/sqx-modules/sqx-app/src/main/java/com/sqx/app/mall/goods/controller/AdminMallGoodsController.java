package com.sqx.app.mall.goods.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.mall.goods.domain.bo.*;
import com.sqx.app.mall.goods.domain.vo.MallGoodsVo;
import com.sqx.app.mall.goods.service.MallGoodsService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "管理端-商城商品")
@RestController
@RequestMapping("/admin/mall/goods")
public class AdminMallGoodsController {

    @Resource
    private MallGoodsService mallGoodsService;

    @Operation(summary = "保存")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated MallGoodsSaveBo bo) {
        mallGoodsService.saveInfo(bo);
        return Result.success();
    }

    @Operation(summary = "分页")
    @PostMapping("page")
    public Result<IPage<MallGoodsVo>> page(@RequestBody @Validated MallGoodsPageBo bo) {
        return Result.success(mallGoodsService.pageInfo(bo, false));
    }

    @Operation(summary = "详情")
    @PostMapping("info")
    public Result<MallGoodsVo> info(@RequestBody @Validated MallGoodsInfoBo bo) {
        return Result.success(mallGoodsService.info(bo, false));
    }

    @Operation(summary = "更新")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated MallGoodsUpdateBo bo) {
        mallGoodsService.updateInfo(bo);
        return Result.success();
    }

    @Operation(summary = "删除")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated MallGoodsInfoBo bo) {
        mallGoodsService.delete(bo);
        return Result.success();
    }

    @Operation(summary = "上下架")
    @PostMapping("shelf")
    public Result<Void> shelf(@RequestBody @Validated MallGoodsShelfBo bo) {
        mallGoodsService.updateShelf(bo);
        return Result.success();
    }
}
