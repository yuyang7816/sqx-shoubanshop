package com.sqx.app.welfare.cdk.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.welfare.cdk.db.service.IWelfareCdkRecordService;
import com.sqx.app.welfare.cdk.db.service.IWelfareCdkService;
import com.sqx.app.welfare.cdk.domain.bo.CdkRedeemBo;
import com.sqx.app.welfare.cdk.domain.entity.WelfareCdk;
import com.sqx.app.welfare.cdk.domain.entity.WelfareCdkRecord;
import com.sqx.app.welfare.cdk.domain.vo.CdkRedeemVo;
import com.sqx.app.welfare.cdk.service.CdkRedeemService;
import com.sqx.app.welfare.support.WelfareRewardGranter;
import com.sqx.common.core.exception.BizException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Objects;

@Service
public class CdkRedeemServiceImpl implements CdkRedeemService {

    private static final int STATUS_ENABLED = 1;

    @Resource
    private IWelfareCdkService iWelfareCdkService;
    @Resource
    private IWelfareCdkRecordService iWelfareCdkRecordService;
    @Resource
    private WelfareRewardGranter welfareRewardGranter;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CdkRedeemVo redeem(Long userId, CdkRedeemBo bo) {
        WelfareCdk cdk = iWelfareCdkService.getOne(new LambdaQueryWrapper<WelfareCdk>()
                .eq(WelfareCdk::getCode, bo.getCode().trim()));
        if (cdk == null) {
            throw new BizException(AppError.WELFARE_CDK_NOT_FOUND);
        }
        validateCdk(cdk);
        long redeemed = iWelfareCdkRecordService.count(new LambdaQueryWrapper<WelfareCdkRecord>()
                .eq(WelfareCdkRecord::getCdkId, cdk.getId())
                .eq(WelfareCdkRecord::getUserId, userId));
        if (redeemed > 0) {
            throw new BizException(AppError.WELFARE_CDK_ALREADY_REDEEMED);
        }
        boolean updated = iWelfareCdkService.update(new LambdaUpdateWrapper<WelfareCdk>()
                .eq(WelfareCdk::getId, cdk.getId())
                .eq(WelfareCdk::getUsedCount, cdk.getUsedCount())
                .set(WelfareCdk::getUsedCount, cdk.getUsedCount() + 1));
        if (!updated) {
            throw new BizException(AppError.WELFARE_CDK_NOT_AVAILABLE);
        }
        WelfareCdkRecord record = new WelfareCdkRecord();
        record.setCdkId(cdk.getId());
        record.setUserId(userId);
        iWelfareCdkRecordService.save(record);
        welfareRewardGranter.grant(userId, cdk.getRewardType(), cdk.getRewardValue(),
                WelfareRewardGranter.BIZ_CDK, cdk.getId(), "CDK兑换");
        CdkRedeemVo vo = new CdkRedeemVo();
        vo.setRewardType(cdk.getRewardType());
        vo.setRewardValue(cdk.getRewardValue());
        return vo;
    }

    private void validateCdk(WelfareCdk cdk) {
        if (!Objects.equals(cdk.getStatus(), STATUS_ENABLED)) {
            throw new BizException(AppError.WELFARE_CDK_DISABLED);
        }
        LocalDateTime now = LocalDateTime.now();
        if (cdk.getStartTime() != null && now.isBefore(cdk.getStartTime())) {
            throw new BizException(AppError.WELFARE_CDK_NOT_STARTED);
        }
        if (cdk.getEndTime() != null && now.isAfter(cdk.getEndTime())) {
            throw new BizException(AppError.WELFARE_CDK_EXPIRED);
        }
        int usedCount = cdk.getUsedCount() == null ? 0 : cdk.getUsedCount();
        if (cdk.getTotalCount() != null && cdk.getTotalCount() > 0
                && usedCount >= cdk.getTotalCount()) {
            throw new BizException(AppError.WELFARE_CDK_EXHAUSTED);
        }
    }
}
