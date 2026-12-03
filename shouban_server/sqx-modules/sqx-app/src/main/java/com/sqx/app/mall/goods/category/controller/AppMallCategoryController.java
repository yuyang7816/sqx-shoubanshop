package com.sqx.app.mall.goods.category.controller;

import com.sqx.app.mall.goods.category.domain.vo.MallCategoryVo;
import com.sqx.app.mall.goods.category.service.MallCategoryService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "用户端-商城分类")
@RestController
@RequestMapping("/app/mall/category")
public class AppMallCategoryController {

    @Resource
    private MallCategoryService mallCategoryService;

    @Operation(summary = "展示中的分类列表")
    @GetMapping("list")
    public Result<List<MallCategoryVo>> list() {
        return Result.success(mallCategoryService.listEnabled());
    }
}
