package com.sqx.app.feedback.service.impl;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.feedback.db.service.IFeedbackService;
import com.sqx.app.feedback.domain.bo.FeedbackAdminPageBo;
import com.sqx.app.feedback.domain.bo.FeedbackInfoBo;
import com.sqx.app.feedback.domain.bo.FeedbackSaveBo;
import com.sqx.app.feedback.domain.bo.FeedbackStatusBo;
import com.sqx.app.feedback.domain.entity.Feedback;
import com.sqx.app.feedback.domain.vo.FeedbackVo;
import com.sqx.app.feedback.service.FeedbackService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class FeedbackServiceImpl implements FeedbackService {

    @Resource
    private IFeedbackService iFeedbackService;
    @Resource
    private IUserService iUserService;

    @Override
    public void save(Long userId, FeedbackSaveBo bo) {
        String content = resolveContent(bo);
        if (StringUtils.isBlank(content)) {
            throw new BizException("反馈内容不能为空");
        }

        Feedback feedback = new Feedback();
        feedback.setUserId(userId);
        feedback.setContact(bo.getContact());
        feedback.setContent(content);
        feedback.setDeviceInfo(bo.getOpinion());
        feedback.setStatus(0);
        iFeedbackService.save(feedback);
    }

    @Override
    public IPage<FeedbackVo> adminPage(FeedbackAdminPageBo bo) {
        Page<Feedback> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<Feedback>()
                .like(StringUtils.isNotBlank(bo.getContact()), Feedback::getContact, bo.getContact())
                .eq(bo.getStatus() != null, Feedback::getStatus, bo.getStatus())
                .orderByDesc(Feedback::getCreateTime);
        if (StringUtils.isNotBlank(bo.getUserPhone())) {
            List<UserEntity> users = iUserService.list(new LambdaQueryWrapper<UserEntity>()
                    .eq(UserEntity::getPhone, bo.getUserPhone().trim()));
            if (CollectionUtils.isEmpty(users)) {
                return PageUtil.copyPage(page, Collections.emptyList());
            }
            Set<Long> userIds = users.stream().map(UserEntity::getUserId).collect(Collectors.toSet());
            wrapper.in(Feedback::getUserId, userIds);
        }
        IPage<Feedback> iPage = iFeedbackService.page(page, wrapper);
        Map<Long, UserEntity> userMap = loadUserMap(iPage.getRecords());
        List<FeedbackVo> voList = iPage.getRecords().stream()
                .map(record -> toVo(record, userMap.get(record.getUserId())))
                .collect(Collectors.toList());
        return PageUtil.copyPage(iPage, voList);
    }

    @Override
    public FeedbackVo adminInfo(FeedbackInfoBo bo) {
        Feedback feedback = requireFeedback(bo.getId());
        UserEntity user = iUserService.getById(feedback.getUserId());
        return toVo(feedback, user);
    }

    @Override
    public void updateStatus(FeedbackStatusBo bo) {
        Feedback feedback = requireFeedback(bo.getId());
        if (!Objects.equals(bo.getStatus(), 0) && !Objects.equals(bo.getStatus(), 1)) {
            throw new BizException("反馈状态仅支持 0 或 1");
        }
        feedback.setStatus(bo.getStatus());
        iFeedbackService.updateById(feedback);
    }

    @Override
    public void delete(FeedbackInfoBo bo) {
        requireFeedback(bo.getId());
        iFeedbackService.removeById(bo.getId());
    }

    private Feedback requireFeedback(Long id) {
        Feedback feedback = iFeedbackService.getById(id);
        if (feedback == null) {
            throw new BizException(AppError.FEEDBACK_NOT_FOUND);
        }
        return feedback;
    }

    private Map<Long, UserEntity> loadUserMap(List<Feedback> records) {
        if (CollectionUtils.isEmpty(records)) {
            return Collections.emptyMap();
        }
        Set<Long> userIds = records.stream().map(Feedback::getUserId).filter(Objects::nonNull).collect(Collectors.toSet());
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, user -> user, (a, b) -> a));
    }

    private FeedbackVo toVo(Feedback feedback, UserEntity user) {
        FeedbackVo vo = new FeedbackVo();
        BeanUtils.copyProperties(feedback, vo);
        if (user != null) {
            vo.setUserName(user.getUserName());
            vo.setUserPhone(user.getPhone());
        }
        return vo;
    }

    /**
     * 兼容 uniapp 旧字段 opinion（JSON 字符串），优先取其中的 content。
     */
    private String resolveContent(FeedbackSaveBo bo) {
        if (StringUtils.isNotBlank(bo.getContent())) {
            return bo.getContent();
        }
        if (StringUtils.isBlank(bo.getOpinion())) {
            return null;
        }
        try {
            JSONObject payload = JSONObject.parseObject(bo.getOpinion());
            String nestedContent = payload.getString("content");
            if (StringUtils.isNotBlank(nestedContent)) {
                return nestedContent;
            }
        } catch (Exception ignored) {
            // opinion 非 JSON 时按纯文本保存
        }
        return bo.getOpinion();
    }
}
