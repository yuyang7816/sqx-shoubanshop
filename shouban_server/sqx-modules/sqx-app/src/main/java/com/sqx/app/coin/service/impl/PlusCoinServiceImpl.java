package com.sqx.app.coin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.support.AdminUserQuerySupport;
import com.sqx.app.coin.db.service.IPlusCoinLedgerService;
import com.sqx.app.coin.db.service.IUserPlusCoinService;
import com.sqx.app.coin.domain.bo.AdminInvitePlusCoinPageBo;
import com.sqx.app.coin.domain.bo.PlusCoinLedgerPageBo;
import com.sqx.app.coin.domain.entity.PlusCoinLedger;
import com.sqx.app.coin.domain.entity.UserPlusCoin;
import com.sqx.app.coin.domain.vo.AdminInvitePlusCoinVo;
import com.sqx.app.coin.domain.vo.PlusCoinBalanceVo;
import com.sqx.app.coin.domain.vo.PlusCoinLedgerVo;
import com.sqx.app.coin.domain.vo.UserInvitePlusCoinSumVo;
import com.sqx.app.coin.service.PlusCoinService;
import com.sqx.app.welfare.support.WelfareRewardGranter;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class PlusCoinServiceImpl implements PlusCoinService {

    @Resource
    private IUserPlusCoinService iUserPlusCoinService;
    @Resource
    private IPlusCoinLedgerService iPlusCoinLedgerService;
    @Resource
    private AdminUserQuerySupport adminUserQuerySupport;

    private static final List<Integer> INVITE_BIZ_TYPES = Arrays.asList(
            WelfareRewardGranter.BIZ_INVITE,
            WelfareRewardGranter.BIZ_INVITE_ORDER_L1,
            WelfareRewardGranter.BIZ_INVITE_ORDER_L2
    );

    @Override
    public PlusCoinBalanceVo balance(Long userId) {
        UserPlusCoin account = iUserPlusCoinService.getOne(new LambdaQueryWrapper<UserPlusCoin>()
                .eq(UserPlusCoin::getUserId, userId));
        PlusCoinBalanceVo vo = new PlusCoinBalanceVo();
        if (account == null) {
            vo.setBalance(BigDecimal.ZERO);
            vo.setTotalIncome(BigDecimal.ZERO);
            vo.setTotalExpense(BigDecimal.ZERO);
            return vo;
        }
        vo.setBalance(account.getBalance());
        vo.setTotalIncome(account.getTotalIncome());
        vo.setTotalExpense(account.getTotalExpense());
        return vo;
    }

    @Override
    public IPage<PlusCoinLedgerVo> ledgerPage(Long userId, PlusCoinLedgerPageBo bo) {
        return queryLedgerByBizTypes(userId, bo, null);
    }

    @Override
    public IPage<PlusCoinLedgerVo> inviteLedgerPage(Long userId, PlusCoinLedgerPageBo bo) {
        return queryLedgerByBizTypes(userId, bo, INVITE_BIZ_TYPES);
    }

    @Override
    public Map<Long, UserInvitePlusCoinSumVo> sumInvitePlusCoinByUserIds(List<Long> userIds) {
        return iPlusCoinLedgerService.sumInvitePlusCoinByUserIds(userIds);
    }

    @Override
    public IPage<AdminInvitePlusCoinVo> adminInviteLedgerPage(AdminInvitePlusCoinPageBo bo) {
        Page<PlusCoinLedger> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        AdminUserQuerySupport.UserFilterResult userFilter = adminUserQuerySupport.resolveFilter(
                bo.getUserId(), bo.getUserPhone());
        if (userFilter.isEmptyPage()) {
            return PageUtil.copyPage(page, Collections.emptyList());
        }

        LambdaQueryWrapper<PlusCoinLedger> wrapper = new LambdaQueryWrapper<PlusCoinLedger>()
                .eq(PlusCoinLedger::getDirection, 1)
                .in(PlusCoinLedger::getBizType, INVITE_BIZ_TYPES)
                .orderByDesc(PlusCoinLedger::getCreateTime);
        if (userFilter.getUserIds() != null) {
            wrapper.in(PlusCoinLedger::getUserId, userFilter.getUserIds());
        }
        if (Objects.equals(bo.getLevel(), 2)) {
            wrapper.eq(PlusCoinLedger::getBizType, WelfareRewardGranter.BIZ_INVITE_ORDER_L2);
        } else if (Objects.equals(bo.getLevel(), 1)) {
            wrapper.in(PlusCoinLedger::getBizType, Arrays.asList(
                    WelfareRewardGranter.BIZ_INVITE,
                    WelfareRewardGranter.BIZ_INVITE_ORDER_L1
            ));
        }

        IPage<PlusCoinLedger> iPage = iPlusCoinLedgerService.page(page, wrapper);
        List<AdminInvitePlusCoinVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            Map<Long, UserEntity> userMap = adminUserQuerySupport.loadUserMap(
                    iPage.getRecords(), PlusCoinLedger::getUserId);
            for (PlusCoinLedger record : iPage.getRecords()) {
                AdminInvitePlusCoinVo vo = new AdminInvitePlusCoinVo();
                vo.setId(record.getId());
                vo.setUserId(record.getUserId());
                vo.setAmount(record.getAmount());
                vo.setBizType(record.getBizType());
                vo.setLevel(resolveInviteLevel(record.getBizType()));
                vo.setRemark(record.getRemark());
                vo.setCreateTime(record.getCreateTime());
                if (isOrderInviteBizType(record.getBizType())) {
                    vo.setOrderId(record.getBizId());
                }
                UserEntity user = userMap.get(record.getUserId());
                adminUserQuerySupport.fillUserFields(user, vo);
                voList.add(vo);
            }
        }
        return PageUtil.copyPage(iPage, voList);
    }

    private int resolveInviteLevel(Integer bizType) {
        return Objects.equals(bizType, WelfareRewardGranter.BIZ_INVITE_ORDER_L2) ? 2 : 1;
    }

    private boolean isOrderInviteBizType(Integer bizType) {
        return Objects.equals(bizType, WelfareRewardGranter.BIZ_INVITE_ORDER_L1)
                || Objects.equals(bizType, WelfareRewardGranter.BIZ_INVITE_ORDER_L2);
    }

    private IPage<PlusCoinLedgerVo> queryLedgerByBizTypes(Long userId, PlusCoinLedgerPageBo bo, List<Integer> bizTypes) {
        Page<PlusCoinLedger> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<PlusCoinLedger> wrapper = new LambdaQueryWrapper<PlusCoinLedger>()
                .eq(PlusCoinLedger::getUserId, userId)
                .orderByDesc(PlusCoinLedger::getCreateTime);
        if (bizTypes != null && !bizTypes.isEmpty()) {
            wrapper.in(PlusCoinLedger::getBizType, bizTypes);
        }
        IPage<PlusCoinLedger> iPage = iPlusCoinLedgerService.page(page, wrapper);
        List<PlusCoinLedgerVo> voList = iPage.getRecords().stream().map(item -> {
            PlusCoinLedgerVo vo = new PlusCoinLedgerVo();
            BeanUtils.copyProperties(item, vo);
            return vo;
        }).collect(Collectors.toList());
        return PageUtil.copyPage(iPage, voList);
    }
}
