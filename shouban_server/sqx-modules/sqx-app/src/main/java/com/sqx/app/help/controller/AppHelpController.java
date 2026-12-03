package com.sqx.app.help.controller;

import com.sqx.app.help.domain.bo.HelpArticleInfoBo;
import com.sqx.app.help.domain.vo.HelpArticleVo;
import com.sqx.app.help.domain.vo.HelpCategoryVo;
import com.sqx.app.help.service.HelpService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "用户端-帮助中心")
@RestController
@RequestMapping("/app/help")
public class AppHelpController {

    @Resource
    private HelpService helpService;

    @Operation(summary = "帮助分类列表")
    @GetMapping("category/list")
    public Result<List<HelpCategoryVo>> categoryList() {
        return Result.success(helpService.categoryList());
    }

    @Operation(summary = "帮助文章详情")
    @PostMapping("article/info")
    public Result<HelpArticleVo> articleInfo(@RequestBody @Validated HelpArticleInfoBo bo) {
        return Result.success(helpService.articleInfo(bo));
    }
}
