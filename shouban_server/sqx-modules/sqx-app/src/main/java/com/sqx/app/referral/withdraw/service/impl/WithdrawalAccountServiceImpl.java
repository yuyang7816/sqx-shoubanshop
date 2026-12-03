package com.sqx.app.referral.withdraw.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.support.AdminUserQuerySupport;
import com.sqx.app.referral.withdraw.db.service.IWithdrawalAccountService;
import com.sqx.app.referral.withdraw.domain.bo.WithdrawalAccountInfoBo;
import com.sqx.app.referral.withdraw.domain.bo.WithdrawalAccountPageBo;
import com.sqx.app.referral.withdraw.domain.bo.WithdrawalAccountSaveBo;
import com.sqx.app.referral.withdraw.domain.bo.WithdrawalAccountUpdateBo;
import com.sqx.app.referral.withdraw.domain.entity.WithdrawalAccount;
import com.sqx.app.referral.withdraw.domain.vo.WithdrawalAccountVo;
import com.sqx.app.referral.withdraw.service.WithdrawalAccountService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 提现账号 服务实现类
 *
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-06-20 14:02:39
 */
@Slf4j
@Service
public class WithdrawalAccountServiceImpl implements WithdrawalAccountService {

    @Resource
    private IWithdrawalAccountService iWithdrawalAccountService;
    @Resource
    private AdminUserQuerySupport adminUserQuerySupport;

    private static final int TYPE_ALIPAY = 1;
    private static final int TYPE_WECHAT = 2;

    @Override
    public void saveInfo(WithdrawalAccountSaveBo withdrawalAccountSaveBo) {
        validateAccount(
                withdrawalAccountSaveBo.getType(),
                withdrawalAccountSaveBo.getAccountName(),
                withdrawalAccountSaveBo.getAccountNumber()
        );

        WithdrawalAccount existing = getUserWithdrawalAccount(
                withdrawalAccountSaveBo.getUserId(),
                withdrawalAccountSaveBo.getType()
        );
        if (existing != null) {
            existing.setAccountName(StringUtils.trimToNull(withdrawalAccountSaveBo.getAccountName()));
            existing.setAccountNumber(StringUtils.trim(withdrawalAccountSaveBo.getAccountNumber()));
            iWithdrawalAccountService.updateById(existing);
            return;
        }

        WithdrawalAccount withdrawalAccount = new WithdrawalAccount();
        BeanUtils.copyProperties(withdrawalAccountSaveBo, withdrawalAccount);
        withdrawalAccount.setAccountName(StringUtils.trimToNull(withdrawalAccount.getAccountName()));
        withdrawalAccount.setAccountNumber(StringUtils.trim(withdrawalAccount.getAccountNumber()));
        iWithdrawalAccountService.save(withdrawalAccount);
    }

    @Override
    public IPage<WithdrawalAccountVo> pageInfo(WithdrawalAccountPageBo withdrawalAccountPageBo) {
        Page<WithdrawalAccount> initPage = PageUtil.initPage(withdrawalAccountPageBo.getPage(), withdrawalAccountPageBo.getLimit());
        boolean adminMode = Objects.equals(withdrawalAccountPageBo.getSource(), 1);

        AdminUserQuerySupport.UserFilterResult userFilter = adminUserQuerySupport.resolveFilter(
                adminMode ? withdrawalAccountPageBo.getUserId() : withdrawalAccountPageBo.getUserId(),
                adminMode ? withdrawalAccountPageBo.getUserPhone() : null);
        if (adminMode && userFilter.isEmptyPage()) {
            return PageUtil.copyPage(initPage, Collections.emptyList());
        }

        QueryWrapper<WithdrawalAccount> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .like(StringUtils.isNotBlank(withdrawalAccountPageBo.getAccountName()), WithdrawalAccount::getAccountName, withdrawalAccountPageBo.getAccountName())
                .like(StringUtils.isNotBlank(withdrawalAccountPageBo.getAccountNumber()), WithdrawalAccount::getAccountNumber, withdrawalAccountPageBo.getAccountNumber())
                .eq(Objects.nonNull(withdrawalAccountPageBo.getType()), WithdrawalAccount::getType, withdrawalAccountPageBo.getType())
                .orderByDesc(WithdrawalAccount::getCreateTime);

        if (adminMode) {
            if (userFilter.getUserIds() != null) {
                queryWrapper.lambda().in(WithdrawalAccount::getUserId, userFilter.getUserIds());
            }
        } else if (withdrawalAccountPageBo.getUserId() != null) {
            queryWrapper.lambda().eq(WithdrawalAccount::getUserId, withdrawalAccountPageBo.getUserId());
        } else {
            return PageUtil.copyPage(initPage, Collections.emptyList());
        }

        IPage<WithdrawalAccount> iPage = iWithdrawalAccountService.page(initPage, queryWrapper);
        List<WithdrawalAccountVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            Map<Long, UserEntity> userMap = adminUserQuerySupport.loadUserMap(iPage.getRecords(), WithdrawalAccount::getUserId);
            for (WithdrawalAccount record : iPage.getRecords()) {
                WithdrawalAccountVo vo = new WithdrawalAccountVo();
                BeanUtils.copyProperties(record, vo);
                UserEntity user = userMap.get(record.getUserId());
                if (user != null) {
                    vo.setUserName(user.getUserName());
                    vo.setUserPhone(user.getPhone());
                }
                voList.add(vo);
            }
        }

        return PageUtil.copyPage(iPage, voList);
    }

    @Override
    public WithdrawalAccountVo info(WithdrawalAccountInfoBo withdrawalAccountInfoBo) {
        WithdrawalAccount withdrawalAccount = iWithdrawalAccountService.getById(withdrawalAccountInfoBo.getId());
        if (Objects.isNull(withdrawalAccount)) {
            throw new BizException("信息不存在");
        }

        WithdrawalAccountVo vo = new WithdrawalAccountVo();
        BeanUtils.copyProperties(withdrawalAccount, vo);
        return vo;
    }

    @Override
    public void updateInfo(WithdrawalAccountUpdateBo withdrawalAccountUpdateBo) {
        validateAccount(
                withdrawalAccountUpdateBo.getType(),
                withdrawalAccountUpdateBo.getAccountName(),
                withdrawalAccountUpdateBo.getAccountNumber()
        );

        WithdrawalAccount withdrawalAccount = new WithdrawalAccount();
        BeanUtils.copyProperties(withdrawalAccountUpdateBo, withdrawalAccount);
        withdrawalAccount.setAccountName(StringUtils.trimToNull(withdrawalAccount.getAccountName()));
        withdrawalAccount.setAccountNumber(StringUtils.trim(withdrawalAccount.getAccountNumber()));

        iWithdrawalAccountService.updateById(withdrawalAccount);
    }

    @Override
    public void delete(WithdrawalAccountInfoBo withdrawalAccountInfoBo) {
        iWithdrawalAccountService.removeById(withdrawalAccountInfoBo.getId());
    }

    @Override
    public WithdrawalAccount getUserWithdrawalAccount(Long userId, Integer type) {
        return iWithdrawalAccountService.getOne(new LambdaQueryWrapper<WithdrawalAccount>()
                .eq(WithdrawalAccount::getUserId, userId)
                .eq(WithdrawalAccount::getType, type)
        );
    }

    private void validateAccount(Integer type, String accountName, String accountNumber) {
        if (type == null) {
            throw new BizException("账户类型不能为空");
        }
        String name = StringUtils.trimToNull(accountName);
        String number = StringUtils.trimToNull(accountNumber);
        if (Objects.equals(type, TYPE_ALIPAY)) {
            if (name == null) {
                throw new BizException("请填写真实姓名");
            }
            if (number == null) {
                throw new BizException("请填写支付宝账号");
            }
            if (looksLikeQrCode(number)) {
                throw new BizException("支付宝账号格式不正确");
            }
            return;
        }
        if (Objects.equals(type, TYPE_WECHAT)) {
            if (number == null) {
                throw new BizException("请上传微信收款码");
            }
            if (!looksLikeQrCode(number)) {
                throw new BizException("请上传有效的微信收款码");
            }
            return;
        }
        throw new BizException("不支持的账户类型");
    }

    private boolean looksLikeQrCode(String value) {
        String normalized = value.toLowerCase();
        return normalized.startsWith("http://")
                || normalized.startsWith("https://")
                || normalized.startsWith("/")
                || normalized.contains(".png")
                || normalized.contains(".jpg")
                || normalized.contains(".jpeg")
                || normalized.contains(".webp");
    }
}
