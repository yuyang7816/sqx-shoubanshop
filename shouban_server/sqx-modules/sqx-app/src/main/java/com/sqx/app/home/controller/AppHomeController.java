package com.sqx.app.home.controller;

import com.sqx.app.home.domain.vo.HomeIndexVo;
import com.sqx.app.home.service.HomeService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "用户端-首页", description = "首页聚合接口")
@RestController
@RequestMapping("/app/home")
public class AppHomeController {

    @Resource
    private HomeService homeService;

    @Operation(summary = "首页聚合", description = "一次返回 Banner、导航、推荐 PLUS/一番赏/商城、发货须知")
    @GetMapping("index")
    public Result<HomeIndexVo> index() {
        return Result.success(homeService.index());
    }
}
