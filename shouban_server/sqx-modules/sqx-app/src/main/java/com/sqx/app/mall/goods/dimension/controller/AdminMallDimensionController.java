package com.sqx.app.mall.goods.dimension.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.mall.goods.dimension.domain.bo.*;
import com.sqx.app.mall.goods.dimension.domain.vo.MallDimensionVo;
import com.sqx.app.mall.goods.dimension.service.MallDimensionService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "管理端-商品尺寸")
@RestController
@RequestMapping("/admin/mall/dimension")
public class AdminMallDimensionController {

    @Resource
    private MallDimensionService mallDimensionService;

    @Operation(summary = "分页")
    @PostMapping("page")
    public Result<IPage<MallDimensionVo>> page(@RequestBody @Validated MallDimensionPageBo bo) {
        return Result.success(mallDimensionService.page(bo));
    }

    @Operation(summary = "详情")
    @PostMapping("info")
    public Result<MallDimensionVo> info(@RequestBody @Validated MallDimensionInfoBo bo) {
        return Result.success(mallDimensionService.info(bo));
    }

    @Operation(summary = "启用列表")
    @PostMapping("list")
    public Result<List<MallDimensionVo>> list() {
        return Result.success(mallDimensionService.listEnabled());
    }

    @Operation(summary = "新增")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated MallDimensionSaveBo bo) {
        mallDimensionService.save(bo);
        return Result.success();
    }

    @Operation(summary = "更新")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated MallDimensionUpdateBo bo) {
        mallDimensionService.update(bo);
        return Result.success();
    }

    @Operation(summary = "删除")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated MallDimensionInfoBo bo) {
        mallDimensionService.delete(bo);
        return Result.success();
    }
}
