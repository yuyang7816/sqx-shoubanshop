package com.sqx.app.help.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.help.domain.bo.*;
import com.sqx.app.help.domain.vo.HelpArticleAdminVo;
import com.sqx.app.help.domain.vo.HelpCategoryAdminVo;
import com.sqx.app.help.service.HelpService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "管理端-帮助中心", description = "帮助分类与文章管理")
@RestController
@RequestMapping("/admin/help")
public class AdminHelpController {

    @Resource
    private HelpService helpService;

    @Operation(summary = "帮助分类分页")
    @PostMapping("category/page")
    public Result<IPage<HelpCategoryAdminVo>> categoryPage(@RequestBody @Validated HelpCategoryPageBo bo) {
        return Result.success(helpService.categoryPage(bo));
    }

    @Operation(summary = "新增帮助分类")
    @PostMapping("category/save")
    public Result<Void> categorySave(@RequestBody @Validated HelpCategorySaveBo bo) {
        helpService.saveCategory(bo);
        return Result.success();
    }

    @Operation(summary = "更新帮助分类")
    @PostMapping("category/update")
    public Result<Void> categoryUpdate(@RequestBody @Validated HelpCategoryUpdateBo bo) {
        helpService.updateCategory(bo);
        return Result.success();
    }

    @Operation(summary = "删除帮助分类")
    @PostMapping("category/delete")
    public Result<Void> categoryDelete(@RequestBody @Validated HelpCategoryInfoBo bo) {
        helpService.deleteCategory(bo);
        return Result.success();
    }

    @Operation(summary = "帮助文章分页")
    @PostMapping("article/page")
    public Result<IPage<HelpArticleAdminVo>> articlePage(@RequestBody @Validated HelpArticlePageBo bo) {
        return Result.success(helpService.articlePage(bo));
    }

    @Operation(summary = "帮助文章详情")
    @PostMapping("article/info")
    public Result<HelpArticleAdminVo> articleInfo(@RequestBody @Validated HelpArticleInfoBo bo) {
        return Result.success(helpService.adminArticleInfo(bo));
    }

    @Operation(summary = "新增帮助文章")
    @PostMapping("article/save")
    public Result<Void> articleSave(@RequestBody @Validated HelpArticleSaveBo bo) {
        helpService.saveArticle(bo);
        return Result.success();
    }

    @Operation(summary = "更新帮助文章")
    @PostMapping("article/update")
    public Result<Void> articleUpdate(@RequestBody @Validated HelpArticleUpdateBo bo) {
        helpService.updateArticle(bo);
        return Result.success();
    }

    @Operation(summary = "删除帮助文章")
    @PostMapping("article/delete")
    public Result<Void> articleDelete(@RequestBody @Validated HelpArticleInfoBo bo) {
        helpService.deleteArticle(bo);
        return Result.success();
    }
}
