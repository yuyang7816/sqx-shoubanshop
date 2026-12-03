package com.sqx.app.address.controller;

import com.sqx.app.address.domain.bo.UserAddressIdBo;
import com.sqx.app.address.domain.bo.UserAddressSaveBo;
import com.sqx.app.address.domain.bo.UserAddressUpdateBo;
import com.sqx.app.address.domain.vo.UserAddressVo;
import com.sqx.app.address.service.UserAddressService;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "用户端-收货地址")
@RestController
@RequestMapping("/app/address")
public class AppAddressController {

    @Resource
    private UserAddressService userAddressService;

    @Login
    @GetMapping("list")
    @Operation(summary = "地址列表")
    public Result<List<UserAddressVo>> list(@RequestAttribute Long userId) {
        return Result.success(userAddressService.list(userId));
    }

    @Login
    @PostMapping("info")
    @Operation(summary = "地址详情")
    public Result<UserAddressVo> info(@RequestAttribute Long userId, @RequestBody @Validated UserAddressIdBo bo) {
        return Result.success(userAddressService.info(userId, bo));
    }

    @Login
    @PostMapping("save")
    @Operation(summary = "新增地址")
    public Result<Void> save(@RequestAttribute Long userId, @RequestBody @Validated UserAddressSaveBo bo) {
        userAddressService.save(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("update")
    @Operation(summary = "编辑地址")
    public Result<Void> update(@RequestAttribute Long userId, @RequestBody @Validated UserAddressUpdateBo bo) {
        userAddressService.update(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("delete")
    @Operation(summary = "删除")
    public Result<Void> delete(@RequestAttribute Long userId, @RequestBody @Validated UserAddressIdBo bo) {
        userAddressService.delete(userId, bo);
        return Result.success();
    }

    @Login
    @PostMapping("setDefault")
    @Operation(summary = "设默认")
    public Result<Void> setDefault(@RequestAttribute Long userId, @RequestBody @Validated UserAddressIdBo bo) {
        userAddressService.setDefault(userId, bo);
        return Result.success();
    }
}
