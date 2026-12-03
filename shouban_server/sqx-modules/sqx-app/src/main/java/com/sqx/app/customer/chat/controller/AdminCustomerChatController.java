package com.sqx.app.customer.chat.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.customer.chat.domain.bo.CustomerChatAdminSendBo;
import com.sqx.app.customer.chat.domain.bo.CustomerChatConversationPageBo;
import com.sqx.app.customer.chat.domain.bo.CustomerChatHistoryBo;
import com.sqx.app.customer.chat.domain.vo.CustomerChatConversationVo;
import com.sqx.app.customer.chat.domain.vo.CustomerChatMessageVo;
import com.sqx.app.customer.chat.service.CustomerChatService;
import com.sqx.common.core.domain.Result;
import com.sqx.system.controller.AbstractController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@Tag(name = "管理端-在线客服")
@RestController
@RequestMapping("/admin/customer-chat")
public class AdminCustomerChatController extends AbstractController {

    @Resource
    private CustomerChatService customerChatService;

    @Operation(summary = "会话列表")
    @PostMapping("conversations")
    public Result<IPage<CustomerChatConversationVo>> conversations(@RequestBody @Validated CustomerChatConversationPageBo bo) {
        return Result.success(customerChatService.adminConversations(bo));
    }

    @Operation(summary = "与指定用户的聊天记录")
    @PostMapping("history")
    public Result<List<CustomerChatMessageVo>> history(@RequestBody @Validated CustomerChatHistoryBo bo) {
        return Result.success(customerChatService.adminHistory(bo));
    }

    @Operation(summary = "发送消息")
    @PostMapping("send")
    public Result<CustomerChatMessageVo> send(@RequestBody @Validated CustomerChatAdminSendBo bo) {
        return Result.success(customerChatService.sendFromAdmin(getUserId(), bo));
    }
}
