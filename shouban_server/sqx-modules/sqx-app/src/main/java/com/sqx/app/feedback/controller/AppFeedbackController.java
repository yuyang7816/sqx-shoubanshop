package com.sqx.app.feedback.controller;

import com.sqx.app.base.auth.auth.annotation.Login;
import com.sqx.app.feedback.domain.bo.FeedbackSaveBo;
import com.sqx.app.feedback.service.FeedbackService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Tag(name = "用户端-意见反馈")
@RestController
@RequestMapping("/app/feedback")
public class AppFeedbackController {

    @Resource
    private FeedbackService feedbackService;

    @Operation(summary = "提交反馈", description = "需登录；兼容 uniapp opinion JSON 字段")
    @Login
    @PostMapping("save")
    public Result<Void> save(@RequestAttribute Long userId, @RequestBody @Validated FeedbackSaveBo bo) {
        feedbackService.save(userId, bo);
        return Result.success();
    }
}
