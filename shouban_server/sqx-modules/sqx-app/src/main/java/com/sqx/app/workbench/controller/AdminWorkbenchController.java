package com.sqx.app.workbench.controller;

import com.sqx.app.workbench.service.AdminDashboardService;
import com.sqx.app.workbench.service.AdminMenuBadgeService;
import com.sqx.app.workbench.domain.vo.DashboardTabsVo;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

@Tag(name = "管理端-工作台")
@RestController
@RequestMapping("/admin/workbench")
public class AdminWorkbenchController {

    @Resource
    private AdminMenuBadgeService adminMenuBadgeService;
    @Resource
    private AdminDashboardService adminDashboardService;

    @PostMapping("menu-badges")
    @Operation(summary = "侧边栏菜单角标")
    public Result<Map<String, Long>> menuBadges() {
        return Result.success(adminMenuBadgeService.menuBadges());
    }

    @PostMapping("dashboard-tabs")
    @Operation(summary = "数据统计 Tab 指标")
    public Result<DashboardTabsVo> dashboardTabs() {
        return Result.success(adminDashboardService.dashboardTabs());
    }
}
