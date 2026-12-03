package com.sqx.app.mall.goods.brand.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.mall.goods.brand.domain.bo.*;
import com.sqx.app.mall.goods.brand.domain.vo.MallBrandVo;
import com.sqx.app.mall.goods.brand.service.MallBrandService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "管理端-商品品牌")
@RestController
@RequestMapping("/admin/mall/brand")
public class AdminMallBrandController {

    @Resource
    private MallBrandService mallBrandService;

    @Operation(summary = "分页")
    @PostMapping("page")
    public Result<IPage<MallBrandVo>> page(@RequestBody @Validated MallBrandPageBo bo) {
        return Result.success(mallBrandService.page(bo));
    }

    @Operation(summary = "详情")
    @PostMapping("info")
    public Result<MallBrandVo> info(@RequestBody @Validated MallBrandInfoBo bo) {
        return Result.success(mallBrandService.info(bo));
    }

    @Operation(summary = "启用列表")
    @PostMapping("list")
    public Result<List<MallBrandVo>> list() {
        return Result.success(mallBrandService.listEnabled());
    }

    @Operation(summary = "新增")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated MallBrandSaveBo bo) {
        mallBrandService.save(bo);
        return Result.success();
    }

    @Operation(summary = "更新")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated MallBrandUpdateBo bo) {
        mallBrandService.update(bo);
        return Result.success();
    }

    @Operation(summary = "删除")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated MallBrandInfoBo bo) {
        mallBrandService.delete(bo);
        return Result.success();
    }
}
