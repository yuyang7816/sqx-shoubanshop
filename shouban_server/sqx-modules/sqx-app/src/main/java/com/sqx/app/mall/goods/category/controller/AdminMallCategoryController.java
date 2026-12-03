package com.sqx.app.mall.goods.category.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.mall.goods.category.domain.bo.*;
import com.sqx.app.mall.goods.category.domain.vo.MallCategoryVo;
import com.sqx.app.mall.goods.category.service.MallCategoryService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "管理端-商品分类")
@RestController
@RequestMapping("/admin/mall/category")
public class AdminMallCategoryController {

    @Resource
    private MallCategoryService mallCategoryService;

    @Operation(summary = "分页")
    @PostMapping("page")
    public Result<IPage<MallCategoryVo>> page(@RequestBody @Validated MallCategoryPageBo bo) {
        return Result.success(mallCategoryService.page(bo));
    }

    @Operation(summary = "详情")
    @PostMapping("info")
    public Result<MallCategoryVo> info(@RequestBody @Validated MallCategoryInfoBo bo) {
        return Result.success(mallCategoryService.info(bo));
    }

    @Operation(summary = "全部分类列表（下拉）")
    @PostMapping("list")
    public Result<List<MallCategoryVo>> list() {
        return Result.success(mallCategoryService.listAll());
    }

    @Operation(summary = "新增")
    @PostMapping("save")
    public Result<Void> save(@RequestBody @Validated MallCategorySaveBo bo) {
        mallCategoryService.save(bo);
        return Result.success();
    }

    @Operation(summary = "更新")
    @PostMapping("update")
    public Result<Void> update(@RequestBody @Validated MallCategoryUpdateBo bo) {
        mallCategoryService.update(bo);
        return Result.success();
    }

    @Operation(summary = "删除")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated MallCategoryInfoBo bo) {
        mallCategoryService.delete(bo);
        return Result.success();
    }
}
