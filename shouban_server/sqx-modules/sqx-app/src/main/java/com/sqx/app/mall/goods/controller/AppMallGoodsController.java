package com.sqx.app.mall.goods.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.mall.goods.domain.bo.MallGoodsInfoBo;
import com.sqx.app.mall.goods.domain.bo.MallGoodsPageBo;
import com.sqx.app.mall.goods.domain.vo.MallGoodsVo;
import com.sqx.app.mall.goods.service.MallGoodsService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Collections;

@Tag(name = "用户端-商城商品")
@RestController
@RequestMapping("/app/mall/goods")
public class AppMallGoodsController {

    @Resource
    private MallGoodsService mallGoodsService;

    @Operation(summary = "商品分页")
    @PostMapping("page")
    public Result<IPage<MallGoodsVo>> page(@RequestBody @Validated MallGoodsPageBo bo) {
        return Result.success(mallGoodsService.pageInfo(bo, true));
    }

    @Operation(summary = "商品搜索")
    @PostMapping("search")
    public Result<IPage<MallGoodsVo>> search(@RequestBody @Validated MallGoodsPageBo bo) {
        if (StringUtils.isBlank(bo.getKeyword())) {
            Page<MallGoodsVo> empty = new Page<>(bo.getPage(), bo.getLimit());
            empty.setTotal(0);
            empty.setRecords(Collections.emptyList());
            return Result.success(empty);
        }
        return Result.success(mallGoodsService.pageInfo(bo, true));
    }

    @Operation(summary = "商品详情")
    @PostMapping("info")
    public Result<MallGoodsVo> info(@RequestBody @Validated MallGoodsInfoBo bo) {
        return Result.success(mallGoodsService.info(bo, true));
    }
}
