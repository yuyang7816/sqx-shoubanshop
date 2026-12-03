package com.sqx.app.customer.chat.service.impl;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.support.UserAvatarSupport;
import com.sqx.app.customer.chat.db.service.ICustomerChatMessageService;
import com.sqx.app.customer.chat.domain.bo.CustomerChatAdminSendBo;
import com.sqx.app.customer.chat.domain.bo.CustomerChatConversationPageBo;
import com.sqx.app.customer.chat.domain.bo.CustomerChatHistoryBo;
import com.sqx.app.customer.chat.domain.bo.CustomerChatSendBo;
import com.sqx.app.customer.chat.domain.entity.CustomerChatMessage;
import com.sqx.app.customer.chat.domain.vo.CustomerChatConversationVo;
import com.sqx.app.customer.chat.domain.vo.CustomerChatMessageVo;
import com.sqx.app.customer.chat.domain.vo.CustomerChatSummaryVo;
import com.sqx.app.customer.chat.service.CustomerChatService;
import com.sqx.app.customer.chat.support.CustomerChatMsgType;
import com.sqx.app.customer.chat.support.CustomerChatOrderCardBuilder;
import com.sqx.app.customer.chat.support.CustomerChatPushUtil;
import com.sqx.app.customer.chat.support.CustomerChatSessionHolder;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CustomerChatServiceImpl implements CustomerChatService {

    private static final int SENDER_USER = 1;
    private static final int SENDER_ADMIN = 2;
    private static final int DEFAULT_LIMIT = 50;
    private static final int MAX_LIMIT = 200;

    @Resource
    private ICustomerChatMessageService iCustomerChatMessageService;
    @Resource
    private IUserService iUserService;
    @Resource
    private CustomerChatOrderCardBuilder customerChatOrderCardBuilder;

    @Override
    public CustomerChatMessageVo sendFromUser(Long userId, CustomerChatSendBo bo) {
        int msgType = bo.getMsgType() == null ? CustomerChatMsgType.TEXT : bo.getMsgType();
        if (msgType == CustomerChatMsgType.TEXT) {
            return persistAndPush(userId, SENDER_USER, userId, msgType, normalizeContent(bo.getContent()), null);
        }
        CustomerChatOrderCardBuilder.OrderCardPayload payload =
                customerChatOrderCardBuilder.build(userId, msgType, bo.getRefId());
        return persistAndPush(userId, SENDER_USER, userId, msgType, payload.getContent(), payload.getExtraData());
    }

    @Override
    public CustomerChatMessageVo sendFromAdmin(Long adminId, CustomerChatAdminSendBo bo) {
        UserEntity user = iUserService.getById(bo.getUserId());
        if (user == null) {
            throw new BizException("用户不存在");
        }
        return persistAndPush(bo.getUserId(), SENDER_ADMIN, adminId, CustomerChatMsgType.TEXT,
                normalizeContent(bo.getContent()), null);
    }

    @Override
    public List<CustomerChatMessageVo> userHistory(Long userId, CustomerChatHistoryBo bo) {
        markReadByUser(userId);
        return listHistory(userId, bo);
    }

    @Override
    public CustomerChatSummaryVo userSummary(Long userId) {
        CustomerChatSummaryVo summary = new CustomerChatSummaryVo();
        summary.setUnreadCount(iCustomerChatMessageService.count(new LambdaQueryWrapper<CustomerChatMessage>()
                .eq(CustomerChatMessage::getUserId, userId)
                .eq(CustomerChatMessage::getSenderType, SENDER_ADMIN)
                .eq(CustomerChatMessage::getReadStatus, 0)));
        CustomerChatMessage last = iCustomerChatMessageService.getOne(new LambdaQueryWrapper<CustomerChatMessage>()
                .eq(CustomerChatMessage::getUserId, userId)
                .orderByDesc(CustomerChatMessage::getId)
                .last("LIMIT 1"));
        if (last != null) {
            summary.setLastContent(last.getContent());
            summary.setLastTime(last.getCreateTime());
        }
        return summary;
    }

    @Override
    public void markReadByUser(Long userId) {
        iCustomerChatMessageService.update(new LambdaUpdateWrapper<CustomerChatMessage>()
                .eq(CustomerChatMessage::getUserId, userId)
                .eq(CustomerChatMessage::getSenderType, SENDER_ADMIN)
                .eq(CustomerChatMessage::getReadStatus, 0)
                .set(CustomerChatMessage::getReadStatus, 1));
    }

    @Override
    public List<CustomerChatMessageVo> adminHistory(CustomerChatHistoryBo bo) {
        if (bo.getUserId() == null) {
            throw new BizException("用户ID不能为空");
        }
        markReadByAdmin(bo.getUserId());
        return listHistory(bo.getUserId(), bo);
    }

    @Override
    public IPage<CustomerChatConversationVo> adminConversations(CustomerChatConversationPageBo bo) {
        LambdaQueryWrapper<CustomerChatMessage> wrapper = new LambdaQueryWrapper<CustomerChatMessage>()
                .orderByDesc(CustomerChatMessage::getCreateTime);
        if (StringUtils.isNotBlank(bo.getUserPhone())) {
            List<UserEntity> users = iUserService.list(new LambdaQueryWrapper<UserEntity>()
                    .eq(UserEntity::getPhone, bo.getUserPhone().trim()));
            if (CollectionUtils.isEmpty(users)) {
                Page<CustomerChatConversationVo> empty = PageUtil.initPage(bo.getPage(), bo.getLimit());
                return PageUtil.copyPage(empty, Collections.emptyList());
            }
            Set<Long> userIds = users.stream().map(UserEntity::getUserId).collect(Collectors.toSet());
            wrapper.in(CustomerChatMessage::getUserId, userIds);
        }
        List<CustomerChatMessage> messages = iCustomerChatMessageService.list(wrapper);
        Map<Long, CustomerChatConversationVo> conversationMap = new HashMap<>();
        for (CustomerChatMessage message : messages) {
            CustomerChatConversationVo vo = conversationMap.computeIfAbsent(message.getUserId(), key -> {
                CustomerChatConversationVo item = new CustomerChatConversationVo();
                item.setUserId(key);
                item.setUnreadCount(0L);
                return item;
            });
            if (vo.getLastTime() == null || message.getCreateTime().isAfter(vo.getLastTime())) {
                vo.setLastContent(message.getContent());
                vo.setLastTime(message.getCreateTime());
            }
            if (Objects.equals(message.getSenderType(), SENDER_USER)
                    && Objects.equals(message.getReadStatus(), 0)) {
                vo.setUnreadCount(vo.getUnreadCount() + 1);
            }
        }
        List<CustomerChatConversationVo> all = new ArrayList<>(conversationMap.values());
        all.sort(Comparator.comparing(CustomerChatConversationVo::getLastTime,
                Comparator.nullsLast(Comparator.reverseOrder())));
        int pageNo = bo.getPage() == null || bo.getPage() < 1 ? 1 : bo.getPage().intValue();
        int pageSize = bo.getLimit() == null || bo.getLimit() < 1 ? 20 : bo.getLimit().intValue();
        int from = (pageNo - 1) * pageSize;
        int to = Math.min(from + pageSize, all.size());
        List<CustomerChatConversationVo> pageRecords = from >= all.size()
                ? Collections.emptyList()
                : all.subList(from, to);
        fillUserInfo(pageRecords);
        Page<CustomerChatConversationVo> page = new Page<>(pageNo, pageSize, all.size());
        page.setRecords(pageRecords);
        return page;
    }

    @Override
    public void markReadByAdmin(Long userId) {
        iCustomerChatMessageService.update(new LambdaUpdateWrapper<CustomerChatMessage>()
                .eq(CustomerChatMessage::getUserId, userId)
                .eq(CustomerChatMessage::getSenderType, SENDER_USER)
                .eq(CustomerChatMessage::getReadStatus, 0)
                .set(CustomerChatMessage::getReadStatus, 1));
    }

    @Override
    public void handleWebSocketPayload(String client, Long senderId, String payload) {
        if (StringUtils.isBlank(payload)) {
            return;
        }
        JSONObject json;
        try {
            json = JSON.parseObject(payload);
        } catch (Exception ignored) {
            return;
        }
        if (!"send".equalsIgnoreCase(json.getString("type"))) {
            return;
        }
        String content = json.getString("content");
        if (CustomerChatSessionHolder.CLIENT_APP.equals(client)) {
            CustomerChatSendBo bo = new CustomerChatSendBo();
            bo.setContent(content);
            sendFromUser(senderId, bo);
            return;
        }
        Long userId = json.getLong("userId");
        if (userId == null) {
            return;
        }
        CustomerChatAdminSendBo bo = new CustomerChatAdminSendBo();
        bo.setUserId(userId);
        bo.setContent(content);
        sendFromAdmin(senderId, bo);
    }

    private List<CustomerChatMessageVo> listHistory(Long userId, CustomerChatHistoryBo bo) {
        int limit = resolveLimit(bo.getMessageLimit());
        LambdaQueryWrapper<CustomerChatMessage> wrapper = new LambdaQueryWrapper<CustomerChatMessage>()
                .eq(CustomerChatMessage::getUserId, userId)
                .gt(bo.getAfterId() != null, CustomerChatMessage::getId, bo.getAfterId())
                .orderByAsc(CustomerChatMessage::getId)
                .last("LIMIT " + limit);
        List<CustomerChatMessage> records = iCustomerChatMessageService.list(wrapper);
        UserEntity user = iUserService.getById(userId);
        return records.stream()
                .map(record -> toVo(record, user))
                .collect(Collectors.toList());
    }

    private CustomerChatMessageVo persistAndPush(Long userId, int senderType, Long senderId,
                                                 int msgType, String content, String extraData) {
        CustomerChatMessage message = new CustomerChatMessage();
        message.setUserId(userId);
        message.setSenderType(senderType);
        message.setSenderId(senderId);
        message.setContent(content);
        message.setMsgType(msgType);
        message.setExtraData(extraData);
        // 用户消息：read_status 表示客服是否已读；客服消息：read_status 表示用户是否已读
        message.setReadStatus(0);
        iCustomerChatMessageService.save(message);
        UserEntity user = iUserService.getById(userId);
        CustomerChatMessageVo vo = toVo(message, user);
        if (senderType == SENDER_USER) {
            CustomerChatPushUtil.pushToAllAdmins(vo);
        } else {
            CustomerChatPushUtil.pushToAppUser(userId, vo);
        }
        return vo;
    }

    private void fillUserInfo(List<CustomerChatConversationVo> records) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }
        Set<Long> userIds = records.stream().map(CustomerChatConversationVo::getUserId).collect(Collectors.toSet());
        Map<Long, UserEntity> userMap = iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, item -> item, (a, b) -> a));
        for (CustomerChatConversationVo vo : records) {
            UserEntity user = userMap.get(vo.getUserId());
            if (user != null) {
                vo.setUserName(user.getUserName());
                vo.setUserPhone(user.getPhone());
                vo.setUserAvatar(UserAvatarSupport.resolve(user.getAvatar()));
            }
        }
    }

    private CustomerChatMessageVo toVo(CustomerChatMessage message, UserEntity user) {
        CustomerChatMessageVo vo = new CustomerChatMessageVo();
        BeanUtils.copyProperties(message, vo);
        if (user != null) {
            vo.setUserName(user.getUserName());
            vo.setUserPhone(user.getPhone());
            vo.setUserAvatar(UserAvatarSupport.resolve(user.getAvatar()));
        }
        return vo;
    }

    private String normalizeContent(String content) {
        String value = StringUtils.trimToEmpty(content);
        if (StringUtils.isBlank(value)) {
            throw new BizException("消息内容不能为空");
        }
        if (value.length() > 2000) {
            throw new BizException("消息内容过长");
        }
        return value;
    }

    private int resolveLimit(Integer limit) {
        if (limit == null || limit < 1) {
            return DEFAULT_LIMIT;
        }
        return Math.min(limit, MAX_LIMIT);
    }
}
