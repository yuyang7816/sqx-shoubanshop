package com.sqx.app.feedback.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.feedback.domain.bo.FeedbackAdminPageBo;
import com.sqx.app.feedback.domain.bo.FeedbackInfoBo;
import com.sqx.app.feedback.domain.bo.FeedbackStatusBo;
import com.sqx.app.feedback.domain.vo.FeedbackVo;
import com.sqx.app.feedback.service.FeedbackService;
import com.sqx.common.core.domain.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@Tag(name = "管理端-意见反馈", description = "用户反馈处理")
@RestController
@RequestMapping("/admin/feedback")
public class AdminFeedbackController {

    @Resource
    private FeedbackService feedbackService;

    @Operation(summary = "反馈分页")
    @PostMapping("page")
    public Result<IPage<FeedbackVo>> page(@RequestBody @Validated FeedbackAdminPageBo bo) {
        return Result.success(feedbackService.adminPage(bo));
    }

    @Operation(summary = "反馈详情")
    @PostMapping("info")
    public Result<FeedbackVo> info(@RequestBody @Validated FeedbackInfoBo bo) {
        return Result.success(feedbackService.adminInfo(bo));
    }

    @Operation(summary = "更新处理状态")
    @PostMapping("status")
    public Result<Void> status(@RequestBody @Validated FeedbackStatusBo bo) {
        feedbackService.updateStatus(bo);
        return Result.success();
    }

    @Operation(summary = "删除反馈")
    @PostMapping("delete")
    public Result<Void> delete(@RequestBody @Validated FeedbackInfoBo bo) {
        feedbackService.delete(bo);
        return Result.success();
    }
}
