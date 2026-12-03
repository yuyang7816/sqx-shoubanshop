package com.sqx.app.collection.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.collection.domain.bo.CollectionCheckBo;
import com.sqx.app.collection.domain.bo.CollectionListBo;
import com.sqx.app.collection.domain.bo.CollectionToggleBo;
import com.sqx.app.collection.domain.vo.UserCollectionVo;
import com.sqx.app.collection.service.CollectionService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Map;

@Tag(name = "用户端-收藏")
@RestController
@RequestMapping("/app/collection")
public class AppCollectionController {

    @Resource
    private CollectionService collectionService;

    @Login
    @PostMapping("toggle")
    @Operation(summary = "收藏/取消")
    public Result<Map<String, Boolean>> toggle(@RequestAttribute Long userId,
                                               @RequestBody @Validated CollectionToggleBo bo) {
        return Result.success(collectionService.toggle(userId, bo));
    }

    @Login
    @PostMapping("list")
    @Operation(summary = "收藏列表")
    public Result<IPage<UserCollectionVo>> list(@RequestAttribute Long userId,
                                                @RequestBody @Validated CollectionListBo bo) {
        return Result.success(collectionService.list(userId, bo));
    }

    @Login
    @PostMapping("check")
    @Operation(summary = "是否已收藏")
    public Result<Map<String, Boolean>> check(@RequestAttribute Long userId,
                                              @RequestBody @Validated CollectionCheckBo bo) {
        return Result.success(collectionService.check(userId, bo));
    }
}
