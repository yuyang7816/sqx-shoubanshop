package com.sqx.app.referral.withdraw.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.support.AdminUserQuerySupport;
import com.sqx.app.base.messages.support.AppInboxNotifier;
import com.sqx.app.referral.commission.db.service.IReferralCommissionService;
import com.sqx.app.referral.user.db.service.IReferralUserCommissionService;
import com.sqx.app.referral.user.domain.entity.ReferralUserCommission;
import com.sqx.app.referral.withdraw.db.service.IWithdrawRecordService;
import com.sqx.app.referral.withdraw.db.service.IWithdrawalAccountService;
import com.sqx.app.referral.withdraw.domain.bo.*;
import com.sqx.app.referral.withdraw.domain.entity.WithdrawRecord;
import com.sqx.app.referral.withdraw.domain.entity.WithdrawalAccount;
import com.sqx.app.referral.withdraw.domain.vo.WithdrawRecordVo;
import com.sqx.app.referral.withdraw.service.WithdrawRecordService;
import com.sqx.app.referral.withdraw.support.WithdrawConfigSupport;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 提现记录 服务实现类
 *
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-05 10:10:32
 */
@Service
public class WithdrawRecordServiceImpl implements WithdrawRecordService {

    @Resource
    private IWithdrawRecordService iWithdrawRecordService;
    @Resource
    private IReferralUserCommissionService iReferralUserCommissionService;
    @Resource
    private AdminUserQuerySupport adminUserQuerySupport;
    @Resource
    private IUserService iUserService;
    @Resource
    private IWithdrawalAccountService iWithdrawalAccountService;
    @Resource
    private IReferralCommissionService iReferralCommissionService;
    @Resource
    private WithdrawConfigSupport withdrawConfigSupport;
    @Resource
    private AppInboxNotifier appInboxNotifier;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveInfo(WithdrawRecordSaveBo withdrawRecordSaveBo) {
        // 用户收益余额
        ReferralUserCommission referralUserCommission = iReferralUserCommissionService.getByUserId(withdrawRecordSaveBo.getUserId());
        if (Objects.isNull(referralUserCommission)) {
            throw new BizException("用户收益不存在");
        }

        if (withdrawRecordSaveBo.getAmount().compareTo(referralUserCommission.getCommission()) > 0) {
            throw new BizException("余额不足");
        }

        WithdrawConfigSupport.WithdrawAmountResult amountResult =
                withdrawConfigSupport.validateAndCalculate(withdrawRecordSaveBo.getAmount());

        // 保存提现记录
        WithdrawRecord withdrawRecord = new WithdrawRecord();
        BeanUtils.copyProperties(withdrawRecordSaveBo, withdrawRecord);
        withdrawRecord.setActualAmount(amountResult.getActualAmount());
        withdrawRecord.setServiceFee(amountResult.getServiceFee());
        withdrawRecord.setStatus(1);

        iWithdrawRecordService.save(withdrawRecord);

        // 扣除用户收益余额
        iReferralUserCommissionService.decr(withdrawRecordSaveBo.getUserId(), withdrawRecordSaveBo.getAmount());

        // 用户收益明细
        iReferralCommissionService.saveWithdraw(withdrawRecordSaveBo.getUserId(), withdrawRecordSaveBo.getAmount());
    }

    @Override
    public IPage<WithdrawRecordVo> pageInfo(WithdrawRecordPageBo withdrawRecordPageBo) {
        Page<WithdrawRecord> initPage = PageUtil.initPage(withdrawRecordPageBo.getPage(), withdrawRecordPageBo.getLimit());

        AdminUserQuerySupport.UserFilterResult userFilter = adminUserQuerySupport.resolveFilter(
                withdrawRecordPageBo.getUserId(), withdrawRecordPageBo.getUserPhone());
        if (userFilter.isEmptyPage()) {
            return PageUtil.copyPage(initPage, Collections.emptyList());
        }

        QueryWrapper<WithdrawRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(Objects.nonNull(withdrawRecordPageBo.getStatus()), WithdrawRecord::getStatus, withdrawRecordPageBo.getStatus())
                .orderByDesc(WithdrawRecord::getCreateTime);
        if (userFilter.getUserIds() != null) {
            queryWrapper.lambda().in(WithdrawRecord::getUserId, userFilter.getUserIds());
        }

        IPage<WithdrawRecord> iPage = iWithdrawRecordService.page(initPage, queryWrapper);
        List<WithdrawRecordVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            for (WithdrawRecord record : iPage.getRecords()) {
                WithdrawRecordVo vo = new WithdrawRecordVo();
                BeanUtils.copyProperties(record, vo);
                fillWithdrawRecordVo(vo, record);
                voList.add(vo);
            }
        }

        return PageUtil.copyPage(iPage, voList);
    }

    @Override
    public WithdrawRecordVo info(WithdrawRecordInfoBo withdrawRecordInfoBo) {
        WithdrawRecord withdrawRecord = iWithdrawRecordService.getById(withdrawRecordInfoBo.getId());
        if (Objects.isNull(withdrawRecord)) {
            throw new BizException("信息不存在");
        }

        WithdrawRecordVo vo = new WithdrawRecordVo();
        BeanUtils.copyProperties(withdrawRecord, vo);
        fillWithdrawRecordVo(vo, withdrawRecord);
        return vo;
    }

    private void fillWithdrawRecordVo(WithdrawRecordVo vo, WithdrawRecord record) {
        UserEntity userEntity = iUserService.getById(record.getUserId());
        if (Objects.nonNull(userEntity)) {
            vo.setUserName(userEntity.getUserName());
            vo.setUserPhone(userEntity.getPhone());
        }

        WithdrawalAccount withdrawalAccount = iWithdrawalAccountService.getOne(new LambdaQueryWrapper<WithdrawalAccount>()
                .eq(WithdrawalAccount::getUserId, record.getUserId())
                .eq(WithdrawalAccount::getType, record.getAccountType())
        );
        if (Objects.nonNull(withdrawalAccount)) {
            vo.setWithdrawalAccount(withdrawalAccount);
        }
    }

    @Override
    public void updateInfo(WithdrawRecordUpdateBo withdrawRecordUpdateBo) {
        WithdrawRecord withdrawRecord = new WithdrawRecord();
        BeanUtils.copyProperties(withdrawRecordUpdateBo, withdrawRecord);

        iWithdrawRecordService.updateById(withdrawRecord);
    }

    @Override
    public void delete(WithdrawRecordInfoBo withdrawRecordInfoBo) {
        iWithdrawRecordService.removeById(withdrawRecordInfoBo.getId());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void confirm(WithdrawRecordConfirmBo withdrawRecordConfirmBo) {
        WithdrawRecord withdrawRecord = iWithdrawRecordService.getById(withdrawRecordConfirmBo.getId());
        if (Objects.isNull(withdrawRecord)) {
            throw new BizException("提现信息不存在");
        }

        if (2 == withdrawRecordConfirmBo.getStatus()) {
            // 提现成功
            withdrawRecord.setStatus(2);
            withdrawRecord.setWithdrawTime(LocalDateTime.now());

            iWithdrawRecordService.updateById(withdrawRecord);
            appInboxNotifier.notifyUser(
                    withdrawRecord.getUserId(),
                    "提现到账通知",
                    String.format("您的提现申请（%.2f 元）已处理完成。", withdrawRecord.getAmount()),
                    "/my/wallet/index",
                    withdrawRecord.getId());
        } else if (3 == withdrawRecordConfirmBo.getStatus()) {
            // 拒绝提现
            withdrawRecord.setStatus(3);
            withdrawRecord.setReason(withdrawRecordConfirmBo.getReason());

            iWithdrawRecordService.updateById(withdrawRecord);

            iReferralUserCommissionService.incr(withdrawRecord.getUserId(), withdrawRecord.getAmount());
            iReferralCommissionService.saveRefuseWithdraw(withdrawRecord.getUserId(), withdrawRecord.getAmount());
            appInboxNotifier.notifyUser(
                    withdrawRecord.getUserId(),
                    "提现审核未通过",
                    String.format("您的提现申请（%.2f 元）未通过，原因：%s",
                            withdrawRecord.getAmount(),
                            StringUtils.defaultIfBlank(withdrawRecord.getReason(), "请联系客服")),
                    "/my/wallet/index",
                    withdrawRecord.getId());
        } else {
            throw new BizException("非法操作");
        }
    }
}
