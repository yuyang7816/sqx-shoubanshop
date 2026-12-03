package com.sqx.app.prize.record.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.prize.record.domain.bo.WinRecordPageBo;
import com.sqx.app.prize.record.domain.vo.WinRecordVo;
import com.sqx.app.prize.record.service.WinRecordService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "用户端-中奖记录")
@RestController
@RequestMapping("/app/prize/record")
public class AppWinRecordController {

    @Resource
    private WinRecordService winRecordService;

    @Login
    @PostMapping("page")
    @Operation(summary = "中奖记录分页")
    public Result<IPage<WinRecordVo>> page(@RequestAttribute Long userId,
                                           @RequestBody @Validated WinRecordPageBo bo) {
        return Result.success(winRecordService.page(userId, bo));
    }
}
