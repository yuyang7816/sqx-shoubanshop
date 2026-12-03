package com.sqx.app.account.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.account.db.service.ICancelAccountService;
import com.sqx.app.account.domain.bo.CancelAccountAdminPageBo;
import com.sqx.app.account.domain.bo.CancelAccountCommitBO;
import com.sqx.app.account.domain.bo.CancelAccountInfoBo;
import com.sqx.app.account.domain.bo.CancelAccountProcessBo;
import com.sqx.app.account.domain.entity.CancelAccount;
import com.sqx.app.account.domain.vo.CancelAccountVo;
import com.sqx.app.account.service.CancelAccountService;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CancelAccountServiceImpl implements CancelAccountService {

    private static final int STATUS_COOLING = 0;
    private static final int STATUS_APPROVED = 1;
    private static final int STATUS_REJECTED = 2;
    private static final int USER_STATUS_DISABLED = 2;
    private static final int COOLING_DAYS = 3;

    @Resource
    private ICancelAccountService iCancelAccountService;
    @Resource
    private IUserService iUserService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void commit(Long userId, CancelAccountCommitBO bo) {
        if (userId == null) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }

        UserEntity user = iUserService.getById(userId);
        if (user == null) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }
        if (Objects.equals(user.getStatus(), USER_STATUS_DISABLED)) {
            throw new BizException(AppError.ACCOUNT_ABNORMAL);
        }

        LocalDateTime now = LocalDateTime.now();
        CancelAccount pending = iCancelAccountService.getOne(new LambdaQueryWrapper<CancelAccount>()
                .eq(CancelAccount::getUserId, userId)
                .eq(CancelAccount::getStatus, STATUS_COOLING)
                .last("LIMIT 1"));
        if (pending != null) {
            pending.setReason(buildReason(bo));
            pending.setApplyTime(now);
            pending.setCoolingEndTime(now.plusDays(COOLING_DAYS));
            iCancelAccountService.updateById(pending);
            return;
        }

        CancelAccount record = new CancelAccount();
        record.setUserId(userId);
        record.setReason(buildReason(bo));
        record.setApplyTime(now);
        record.setCoolingEndTime(now.plusDays(COOLING_DAYS));
        record.setStatus(STATUS_COOLING);
        iCancelAccountService.save(record);
    }

    @Override
    public IPage<CancelAccountVo> adminPage(CancelAccountAdminPageBo bo) {
        Page<CancelAccount> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<CancelAccount> wrapper = new LambdaQueryWrapper<CancelAccount>()
                .eq(bo.getStatus() != null, CancelAccount::getStatus, bo.getStatus())
                .orderByDesc(CancelAccount::getApplyTime);
        if (StringUtils.isNotBlank(bo.getUserPhone())) {
            List<UserEntity> users = iUserService.list(new LambdaQueryWrapper<UserEntity>()
                    .eq(UserEntity::getPhone, bo.getUserPhone().trim()));
            if (CollectionUtils.isEmpty(users)) {
                return PageUtil.copyPage(page, Collections.emptyList());
            }
            Set<Long> userIds = users.stream().map(UserEntity::getUserId).collect(Collectors.toSet());
            wrapper.in(CancelAccount::getUserId, userIds);
        }
        IPage<CancelAccount> iPage = iCancelAccountService.page(page, wrapper);
        Map<Long, UserEntity> userMap = loadUserMap(iPage.getRecords());
        List<CancelAccountVo> voList = iPage.getRecords().stream()
                .map(record -> toVo(record, userMap.get(record.getUserId())))
                .collect(Collectors.toList());
        return PageUtil.copyPage(iPage, voList);
    }

    @Override
    public CancelAccountVo adminInfo(CancelAccountInfoBo bo) {
        CancelAccount record = requireRecord(bo.getId());
        UserEntity user = iUserService.getById(record.getUserId());
        return toVo(record, user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void process(CancelAccountProcessBo bo) {
        CancelAccount record = requireRecord(bo.getId());
        if (!Objects.equals(record.getStatus(), STATUS_COOLING)) {
            throw new BizException(AppError.CANCEL_ACCOUNT_STATUS_ERROR);
        }
        if (!Objects.equals(bo.getStatus(), STATUS_APPROVED) && !Objects.equals(bo.getStatus(), STATUS_REJECTED)) {
            throw new BizException(AppError.CANCEL_ACCOUNT_STATUS_ERROR);
        }

        record.setStatus(bo.getStatus());
        record.setProcessTime(LocalDateTime.now());
        if (StringUtils.isNotBlank(bo.getRemark())) {
            record.setReason(bo.getRemark());
        }
        iCancelAccountService.updateById(record);

        if (Objects.equals(bo.getStatus(), STATUS_APPROVED)) {
            disableUser(record.getUserId());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void processExpiredCoolingRequests() {
        LocalDateTime now = LocalDateTime.now();
        List<CancelAccount> expiredRecords = iCancelAccountService.list(new LambdaQueryWrapper<CancelAccount>()
                .eq(CancelAccount::getStatus, STATUS_COOLING)
                .le(CancelAccount::getCoolingEndTime, now));
        if (CollectionUtils.isEmpty(expiredRecords)) {
            return;
        }
        for (CancelAccount record : expiredRecords) {
            record.setStatus(STATUS_APPROVED);
            record.setProcessTime(now);
            iCancelAccountService.updateById(record);
            disableUser(record.getUserId());
        }
    }

    private void disableUser(Long userId) {
        UserEntity update = new UserEntity();
        update.setUserId(userId);
        update.setStatus(USER_STATUS_DISABLED);
        iUserService.updateById(update);
    }

    private CancelAccount requireRecord(Long id) {
        CancelAccount record = iCancelAccountService.getById(id);
        if (record == null) {
            throw new BizException(AppError.CANCEL_ACCOUNT_NOT_FOUND);
        }
        return record;
    }

    private Map<Long, UserEntity> loadUserMap(List<CancelAccount> records) {
        if (CollectionUtils.isEmpty(records)) {
            return Collections.emptyMap();
        }
        Set<Long> userIds = records.stream().map(CancelAccount::getUserId).collect(Collectors.toSet());
        return iUserService.listByIds(userIds).stream()
                .collect(Collectors.toMap(UserEntity::getUserId, user -> user, (a, b) -> a));
    }

    private CancelAccountVo toVo(CancelAccount record, UserEntity user) {
        CancelAccountVo vo = new CancelAccountVo();
        BeanUtils.copyProperties(record, vo);
        if (user != null) {
            vo.setUserName(user.getUserName());
            vo.setUserPhone(user.getPhone());
        }
        return vo;
    }

    private String buildReason(CancelAccountCommitBO bo) {
        if (bo == null) {
            return "用户申请注销";
        }
        if (StringUtils.isNotBlank(bo.getContent())) {
            return bo.getContent();
        }
        if (StringUtils.isNotBlank(bo.getTitle())) {
            return bo.getTitle();
        }
        return "用户申请注销";
    }
}
