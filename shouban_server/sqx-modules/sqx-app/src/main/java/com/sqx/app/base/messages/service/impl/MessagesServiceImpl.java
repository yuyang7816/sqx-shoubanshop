package com.sqx.app.base.messages.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.messages.domain.vo.MessagesVo;
import com.sqx.app.base.messages.db.service.IMessagesService;
import com.sqx.app.base.messages.domain.bo.MessagesInfoBo;
import com.sqx.app.base.messages.domain.bo.MessagesPageBo;
import com.sqx.app.base.messages.domain.bo.MessagesSaveBo;
import com.sqx.app.base.messages.domain.bo.MessagesUpdateBo;
import com.sqx.app.base.messages.domain.entity.Messages;
import com.sqx.app.base.messages.service.MessagesService;
import com.sqx.app.base.messages.support.MessageImChatExclusion;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * 消息信息表 服务实现类
 *
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-15 16:28:04
 */
@Service
public class MessagesServiceImpl implements MessagesService {

    @Resource
    private IMessagesService iMessagesService;

    @Override
    public void saveInfo(MessagesSaveBo messagesSaveBo) {
        Messages messages = new Messages();
        BeanUtils.copyProperties(messagesSaveBo, messages);

        iMessagesService.save(messages);
    }

    @Override
    public IPage<MessagesVo> pageInfo(MessagesPageBo messagesPageBo) {
        Page<Messages> initPage = PageUtil.initPage(messagesPageBo.getPage(), messagesPageBo.getLimit());

        IPage<MessagesVo> voIPage = iMessagesService.pageInfo(initPage, messagesPageBo);
        return voIPage;
    }

    @Override
    public MessagesVo info(MessagesInfoBo messagesInfoBo) {
        Messages messages = iMessagesService.getById(messagesInfoBo.getId());
        if (Objects.isNull(messages)) {
            throw new BizException("信息不存在");
        }

        MessagesVo vo = new MessagesVo();
        BeanUtils.copyProperties(messages, vo);
        return vo;
    }

    @Override
    public void updateInfo(MessagesUpdateBo messagesUpdateBo) {
        Messages messages = new Messages();
        BeanUtils.copyProperties(messagesUpdateBo, messages);

        iMessagesService.updateById(messages);
    }

    @Override
    public void delete(MessagesInfoBo messagesInfoBo) {
        iMessagesService.removeById(messagesInfoBo.getId());
    }

    @Override
    public IPage<MessagesVo> pageForUser(Long userId, MessagesPageBo messagesPageBo) {
        Page<Messages> initPage = PageUtil.initPage(messagesPageBo.getPage(), messagesPageBo.getLimit());
        messagesPageBo.setAppUserId(userId);
        if (messagesPageBo.getExcludeImChat() == null) {
            messagesPageBo.setExcludeImChat(true);
        }
        return iMessagesService.pageInfo(initPage, messagesPageBo);
    }

    @Override
    public MessagesVo infoForUser(Long userId, Long messageId) {
        Messages messages = iMessagesService.getById(messageId);
        assertAccessible(messages, userId);
        if (MessageImChatExclusion.isImChatMessage(messages.getUrl(), messages.getTitle())) {
            throw new BizException("请前往在线客服查看");
        }

        if (!Objects.equals(messages.getIsRead(), 1)) {
            Messages update = new Messages();
            update.setId(messageId);
            update.setIsRead(1);
            iMessagesService.updateById(update);
            messages.setIsRead(1);
        }

        MessagesVo vo = new MessagesVo();
        BeanUtils.copyProperties(messages, vo);
        return vo;
    }

    @Override
    public long unreadCount(Long userId) {
        return iMessagesService.count(buildUserMessageWrapper(userId).eq("is_read", 0));
    }

    @Override
    public void markRead(Long userId, Long messageId) {
        Messages messages = iMessagesService.getById(messageId);
        assertAccessible(messages, userId);

        if (!Objects.equals(messages.getIsRead(), 1)) {
            Messages update = new Messages();
            update.setId(messageId);
            update.setIsRead(1);
            iMessagesService.updateById(update);
        }
    }

    @Override
    public void markAllRead(Long userId) {
        Messages update = new Messages();
        update.setIsRead(1);
        iMessagesService.update(update, buildUserMessageWrapper(userId).eq("is_read", 0));
    }

    private QueryWrapper<Messages> buildUserMessageWrapper(Long userId) {
        QueryWrapper<Messages> wrapper = new QueryWrapper<>();
        wrapper.and(w -> w.eq("user_id", userId)
                .or(w2 -> w2.eq("type", 1)
                        .and(w3 -> w3.isNull("user_id").or().eq("user_id", 0))));
        MessageImChatExclusion.apply(wrapper);
        return wrapper;
    }

    private void assertAccessible(Messages messages, Long userId) {
        if (Objects.isNull(messages)) {
            throw new BizException("信息不存在");
        }
        if (Objects.equals(messages.getUserId(), userId)) {
            return;
        }
        if (Objects.equals(messages.getType(), 1)
                && (Objects.isNull(messages.getUserId()) || Objects.equals(messages.getUserId(), 0L))) {
            return;
        }
        throw new BizException("无权查看该消息");
    }
}
