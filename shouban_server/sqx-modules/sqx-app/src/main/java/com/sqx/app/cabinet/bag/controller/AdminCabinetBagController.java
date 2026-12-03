package com.sqx.app.cabinet.bag.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.cabinet.bag.domain.bo.CabinetBagAdminInfoBo;
import com.sqx.app.cabinet.bag.domain.bo.CabinetBagAdminPageBo;
import com.sqx.app.cabinet.bag.domain.vo.CabinetBagAdminDetailVo;
import com.sqx.app.cabinet.bag.domain.vo.CabinetBagAdminVo;
import com.sqx.app.cabinet.bag.service.CabinetBagService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "管理端-赏袋查询")
@RestController
@RequestMapping("/admin/cabinet/bag")
public class AdminCabinetBagController {

    @Resource
    private CabinetBagService cabinetBagService;

    @Operation(summary = "赏袋分页")
    @PostMapping("page")
    public Result<IPage<CabinetBagAdminVo>> page(@RequestBody @Validated CabinetBagAdminPageBo bo) {
        return Result.success(cabinetBagService.adminPage(bo));
    }

    @Operation(summary = "赏袋详情（含来源订单）")
    @PostMapping("info")
    public Result<CabinetBagAdminDetailVo> info(@RequestBody @Validated CabinetBagAdminInfoBo bo) {
        return Result.success(cabinetBagService.adminInfo(bo));
    }
}
