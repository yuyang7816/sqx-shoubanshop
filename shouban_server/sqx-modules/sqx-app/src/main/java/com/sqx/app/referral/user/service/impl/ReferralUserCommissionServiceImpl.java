package com.sqx.app.referral.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import cn.hutool.core.codec.Base64;
import com.sqx.app.base.enums.ClientEnum;
import com.sqx.app.base.utils.wx.WxUtil;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.mall.order.db.service.IMallOrderService;
import com.sqx.app.mall.order.domain.entity.MallOrder;
import com.sqx.app.referral.commission.db.service.IReferralCommissionService;
import com.sqx.app.referral.commission.domain.entity.ReferralCommission;
import com.sqx.app.referral.commission.domain.vo.ReferralListVo;
import com.sqx.app.referral.user.db.service.IReferralUserCommissionService;
import com.sqx.app.referral.user.domain.bo.ReferralUserCommissionInfoBo;
import com.sqx.app.referral.user.domain.bo.ReferralUserCommissionUpdateBo;
import com.sqx.app.referral.user.domain.entity.ReferralUserCommission;
import com.sqx.app.referral.support.ReferralInviteSupport;
import com.sqx.app.referral.user.domain.vo.ReferralInviteWxacodeVo;
import com.sqx.app.welfare.support.WelfareRewardGranter;
import com.sqx.app.referral.user.domain.vo.ReferralInviteUserVo;
import com.sqx.app.referral.user.domain.vo.ReferralDataVo;
import com.sqx.app.referral.user.domain.vo.ReferralLawyerVo;
import com.sqx.app.referral.user.domain.vo.ReferralUserCommissionVo;
import com.sqx.app.referral.user.service.ReferralUserCommissionService;
import com.sqx.app.utils.DateUtil;
import com.sqx.app.utils.model.StartAndEndTime;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.shiro.utils.UserContextHolder;
import com.sqx.system.db.service.ISysConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 用户佣金 服务实现类
 *
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-04 14:44:53
 */
@Slf4j
@Service
public class ReferralUserCommissionServiceImpl implements ReferralUserCommissionService {

    @Resource
    private IReferralUserCommissionService iReferralUserCommissionService;
    @Resource
    private ISysConfigService iSysConfigService;
    @Resource
    private IUserService iUserService;
    @Resource
    private IReferralCommissionService iReferralCommissionService;
    @Resource
    private IMallOrderService iMallOrderService;
    @Resource
    private ReferralInviteSupport referralInviteSupport;
    @Resource
    private WxUtil wxUtil;
    @Resource
    private WelfareRewardGranter welfareRewardGranter;

    private static final String INVITE_WXACODE_PAGE = "pages/public/register";
    private static final String KEY_LEVEL1_RATE = "biz_referral_commission_rate";
    private static final String KEY_LEVEL2_RATE = "biz_referral_commission_rate_level2";

    @Override
    public ReferralUserCommissionVo info(Long userId) {
        ReferralUserCommission referralUserCommission = iReferralUserCommissionService.getOne(new LambdaQueryWrapper<ReferralUserCommission>().eq(ReferralUserCommission::getUserId, userId));
        if (Objects.isNull(referralUserCommission)) {
            throw new BizException("信息不存在");
        }

        ReferralUserCommissionVo vo = new ReferralUserCommissionVo();
        BeanUtils.copyProperties(referralUserCommission, vo);
        return vo;
    }

    @Override
    public void updateInfo(ReferralUserCommissionUpdateBo referralUserCommissionUpdateBo) {
        ReferralUserCommission referralUserCommission = new ReferralUserCommission();
        BeanUtils.copyProperties(referralUserCommissionUpdateBo, referralUserCommission);

        iReferralUserCommissionService.updateById(referralUserCommission);
    }

    @Override
    public void delete(ReferralUserCommissionInfoBo referralUserCommissionInfoBo) {
        iReferralUserCommissionService.removeById(referralUserCommissionInfoBo.getId());
    }

    @Override
    public void saveUserCommission(Long orderId) {
        MallOrder order = iMallOrderService.getById(orderId);
        if (Objects.isNull(order)) {
            log.info("商城订单不存在, 不计算邀请奖励: {}", orderId);
            return;
        }
        if (order.getPayAmount() == null || order.getPayAmount().compareTo(BigDecimal.ZERO) <= 0) {
            log.info("商城订单实付金额为空, 不计算邀请奖励: {}", orderId);
            return;
        }

        UserEntity userInfo = iUserService.getById(order.getUserId());
        if (Objects.isNull(userInfo)) {
            log.error("用户信息不存在，取消计算邀请奖励");
            return;
        }
        if (StringUtils.isBlank(userInfo.getSuperiorInvitationCode())) {
            log.info("用户无上级邀请码，不计算邀请奖励");
            return;
        }

        UserEntity inviteUserInfo = referralInviteSupport.resolveByInvitationCode(userInfo.getSuperiorInvitationCode());
        if (Objects.isNull(inviteUserInfo)) {
            log.info("邀请用户不存在，不计算邀请奖励");
            return;
        }

        BigDecimal payAmount = order.getPayAmount();
        BigDecimal level1Rate = resolveLevel1CommissionRate(inviteUserInfo);
        grantOrderPlusCoin(orderId, inviteUserInfo.getUserId(), level1Rate, payAmount,
                WelfareRewardGranter.BIZ_INVITE_ORDER_L1, "一级订单分佣");

        if (StringUtils.isBlank(inviteUserInfo.getSuperiorInvitationCode())) {
            return;
        }
        UserEntity level2Inviter = referralInviteSupport.resolveByInvitationCode(inviteUserInfo.getSuperiorInvitationCode());
        if (Objects.isNull(level2Inviter)) {
            log.info("二级邀请用户不存在，跳过二级邀请奖励");
            return;
        }
        BigDecimal level2Rate = resolveLevel2CommissionRate(level2Inviter);
        grantOrderPlusCoin(orderId, level2Inviter.getUserId(), level2Rate, payAmount,
                WelfareRewardGranter.BIZ_INVITE_ORDER_L2, "二级订单分佣");
    }

    private void grantOrderPlusCoin(Long orderId, Long userId, BigDecimal rate, BigDecimal payAmount,
                                    int bizType, String remark) {
        if (orderId == null || userId == null || rate == null || payAmount == null) {
            return;
        }
        BigDecimal reward = payAmount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
        if (reward.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        welfareRewardGranter.grantPlusCoinIfAbsent(userId, reward, bizType, orderId, remark);
    }

    private BigDecimal resolveLevel1CommissionRate(UserEntity inviter) {
        return resolveCommissionRate(inviter.getReferralCommissionRate(), KEY_LEVEL1_RATE, "0.05");
    }

    private BigDecimal resolveLevel2CommissionRate(UserEntity inviter) {
        return resolveCommissionRate(inviter.getReferralCommissionRateLevel2(), KEY_LEVEL2_RATE, "0.02");
    }

    private BigDecimal resolveCommissionRate(BigDecimal userRate, String configKey, String defaultRate) {
        if (userRate != null) {
            return userRate;
        }
        return resolveGlobalCommissionRate(configKey, defaultRate);
    }

    private BigDecimal resolveGlobalCommissionRate(String configKey, String defaultRate) {
        String commissionRateStr = iSysConfigService.getConfigValue(configKey);
        if (StringUtils.isBlank(commissionRateStr)) {
            commissionRateStr = defaultRate;
        }
        return new BigDecimal(commissionRateStr);
    }

    @Override
    public ReferralDataVo referralData(Long userId) {
        UserEntity user = iUserService.getById(userId);
        if (Objects.isNull(user)) {
            throw new BizException("用户不存在");
        }

        // 邀请人数
        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(UserEntity::getSuperiorInvitationCode, user.getInvitationCode());
        long level1Count = iUserService.count(queryWrapper);
        long level2Count = countLevel2Invitees(user.getInvitationCode());

        // 佣金
        BigDecimal commission = iReferralCommissionService.sumUserCommission(userId);
        if (commission == null) {
            commission = BigDecimal.ZERO;
        }

        ReferralDataVo vo = new ReferralDataVo();
        vo.setNum(level1Count);
        vo.setLevel2Num(level2Count);
        vo.setCommission(commission);
        return vo;
    }

    private long countLevel2Invitees(String invitationCode) {
        if (StringUtils.isBlank(invitationCode)) {
            return 0L;
        }
        QueryWrapper<UserEntity> level1Wrapper = new QueryWrapper<>();
        level1Wrapper.lambda()
                .eq(UserEntity::getSuperiorInvitationCode, invitationCode)
                .select(UserEntity::getInvitationCode);
        List<UserEntity> level1Users = iUserService.list(level1Wrapper);
        if (level1Users == null || level1Users.isEmpty()) {
            return 0L;
        }
        List<String> level1Codes = level1Users.stream()
                .map(UserEntity::getInvitationCode)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());
        if (level1Codes.isEmpty()) {
            return 0L;
        }
        QueryWrapper<UserEntity> level2Wrapper = new QueryWrapper<>();
        level2Wrapper.lambda().in(UserEntity::getSuperiorInvitationCode, level1Codes);
        return iUserService.count(level2Wrapper);
    }

    @Override
    public IPage<ReferralInviteUserVo> referralUserList(Long userId) {
        Page<ReferralInviteUserVo> page = new Page<>(1, 200);

        UserEntity user = iUserService.getById(userId);
        if (Objects.isNull(user)) {
            throw new BizException("用户不存在");
        }

        QueryWrapper<UserEntity> level1Wrapper = new QueryWrapper<>();
        level1Wrapper.lambda()
                .eq(UserEntity::getSuperiorInvitationCode, user.getInvitationCode())
                .orderByDesc(UserEntity::getCreateTime);
        List<UserEntity> level1Users = iUserService.list(level1Wrapper);

        List<ReferralInviteUserVo> records = new ArrayList<>();
        for (UserEntity level1User : level1Users) {
            ReferralInviteUserVo vo = toInviteUserVo(level1User, 1, null);
            records.add(vo);
        }

        if (!level1Users.isEmpty()) {
            Map<String, UserEntity> level1ByCode = level1Users.stream()
                    .filter(item -> StringUtils.isNotBlank(item.getInvitationCode()))
                    .collect(Collectors.toMap(UserEntity::getInvitationCode, item -> item, (a, b) -> a));

            if (!level1ByCode.isEmpty()) {
                QueryWrapper<UserEntity> level2Wrapper = new QueryWrapper<>();
                level2Wrapper.lambda()
                        .in(UserEntity::getSuperiorInvitationCode, level1ByCode.keySet())
                        .orderByDesc(UserEntity::getCreateTime);
                List<UserEntity> level2Users = iUserService.list(level2Wrapper);
                for (UserEntity level2User : level2Users) {
                    UserEntity parent = level1ByCode.get(level2User.getSuperiorInvitationCode());
                    String parentName = parent == null ? null : parent.getUserName();
                    records.add(toInviteUserVo(level2User, 2, parentName));
                }
            }
        }

        page.setRecords(records);
        page.setTotal(records.size());
        return page;
    }

    private ReferralInviteUserVo toInviteUserVo(UserEntity userEntity, int level, String parentNickName) {
        ReferralInviteUserVo vo = new ReferralInviteUserVo();
        vo.setUserId(userEntity.getUserId());
        vo.setUserName(userEntity.getUserName());
        vo.setPhone(userEntity.getPhone());
        vo.setLevel(level);
        vo.setParentNickName(parentNickName);
        vo.setCreateTime(userEntity.getCreateTime());
        return vo;
    }

    @Override
    public IPage<ReferralListVo> referralList(Long userId) {
        Page<ReferralCommission> page = new Page<>(1, 200);

        IPage<ReferralListVo> voIPage = iReferralCommissionService.referralList(page, userId);

        return voIPage;
    }

    @Override
    public ReferralLawyerVo lawyer() {
        ReferralCommission referralCommission = iReferralCommissionService.getByUserId(UserContextHolder.getAppUserId());
        if (Objects.isNull(referralCommission)) {
            log.error("用户[{}]资产不存在", UserContextHolder.getAppUserId());
            throw new BizException("用户资产不存在");
        }

        // 昨日收益
        StartAndEndTime startAndEndTime = DateUtil.getStartAndEndTime(LocalDate.now().plusDays(1));
        BigDecimal yesterdayEarn = iReferralCommissionService.sumAmount(UserContextHolder.getAppUserId(), startAndEndTime.getStartTime(), startAndEndTime.getEndTime());

        ReferralLawyerVo vo = new ReferralLawyerVo();
        vo.setAmount(referralCommission.getAmount());
        vo.setYesterdayEarn(yesterdayEarn);
        return vo;
    }

    @Override
    public ReferralInviteWxacodeVo inviteWxacode(Long userId) {
        UserEntity user = iUserService.getById(userId);
        if (Objects.isNull(user) || StringUtils.isBlank(user.getInvitationCode())) {
            throw new BizException("邀请码不存在");
        }
        byte[] imageBytes = wxUtil.getWxacodeUnlimited(
                user.getInvitationCode(),
                INVITE_WXACODE_PAGE,
                280,
                ClientEnum.USER.getCode()
        );
        ReferralInviteWxacodeVo vo = new ReferralInviteWxacodeVo();
        vo.setImageBase64("data:image/png;base64," + Base64.encode(imageBytes));
        return vo;
    }
}
