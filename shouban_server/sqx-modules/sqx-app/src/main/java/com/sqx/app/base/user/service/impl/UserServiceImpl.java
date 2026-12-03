package com.sqx.app.base.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.user.db.service.IUserService;
import com.sqx.app.base.user.domain.bo.DeleteUserBO;
import com.sqx.app.base.user.domain.bo.ForgetPasswordBO;
import com.sqx.app.base.user.domain.bo.ListUserBO;
import com.sqx.app.base.user.domain.bo.UpdateSendMsgBO;
import com.sqx.app.base.user.domain.bo.UpdateUserBO;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.domain.vo.AdminUserListVo;
import com.sqx.app.base.user.domain.vo.AdminUserProfileVo;
import com.sqx.app.base.user.domain.vo.UserVo;
import com.sqx.app.base.user.support.UserAvatarSupport;
import com.sqx.app.base.user.service.UserService;
import com.sqx.app.base.verifyCode.service.VerifyCodeService;
import com.sqx.app.cabinet.bag.domain.vo.CabinetCountVo;
import com.sqx.app.cabinet.bag.service.CabinetBagService;
import com.sqx.app.coin.domain.vo.UserInvitePlusCoinSumVo;
import com.sqx.app.coin.service.PlusCoinService;
import com.sqx.app.mall.order.db.service.IMallOrderService;
import com.sqx.app.mall.order.domain.entity.MallOrder;
import com.sqx.app.mall.order.refund.db.service.IMallRefundService;
import com.sqx.app.mall.order.refund.domain.entity.MallRefund;
import com.sqx.app.mall.order.refund.enums.MallRefundStatus;
import com.sqx.app.prize.draw.db.service.IDrawOrderService;
import com.sqx.app.prize.draw.domain.entity.DrawOrder;
import com.sqx.common.core.domain.Result;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.common.redis.utils.RedisUtil;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author chengming
 * @since 2025/4/24
 */
@Service
public class UserServiceImpl implements UserService {

    @Resource
    private IUserService iUserService;
    @Resource
    private VerifyCodeService verifyCodeService;
    @Resource
    private IMallOrderService iMallOrderService;
    @Resource
    private IMallRefundService iMallRefundService;
    @Resource
    private IDrawOrderService iDrawOrderService;
    @Resource
    private CabinetBagService cabinetBagService;
    @Resource
    private PlusCoinService plusCoinService;

    private static final int RECENT_MALL_ORDER_LIMIT = 5;
    private static final int RECENT_REFUND_LIMIT = 3;

    @Override
    public Result<UserVo> info(Long userId) {
        UserEntity userEntity = iUserService.getById(userId);
        if (Objects.isNull(userEntity)) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }

        UserVo vo = new UserVo();
        BeanUtils.copyProperties(userEntity, vo);
        vo.setAvatar(UserAvatarSupport.resolve(vo.getAvatar()));
        return Result.success(vo);
    }

    @Override
    public Result<AdminUserProfileVo> adminProfile(Long userId) {
        UserEntity userEntity = iUserService.getById(userId);
        if (Objects.isNull(userEntity)) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }

        AdminUserProfileVo vo = new AdminUserProfileVo();
        BeanUtils.copyProperties(userEntity, vo);
        vo.setAvatar(UserAvatarSupport.resolve(vo.getAvatar()));

        vo.setMallOrderCount(iMallOrderService.count(new LambdaQueryWrapper<MallOrder>()
                .eq(MallOrder::getUserId, userId)));
        vo.setPrizeDrawCount(iDrawOrderService.count(new LambdaQueryWrapper<DrawOrder>()
                .eq(DrawOrder::getUserId, userId)));
        CabinetCountVo cabinetCount = cabinetBagService.count(userId);
        vo.setCabinetBagCount(cabinetCount == null || cabinetCount.getCount() == null ? 0L : cabinetCount.getCount());
        vo.setPendingRefundCount(iMallRefundService.count(new LambdaQueryWrapper<MallRefund>()
                .eq(MallRefund::getUserId, userId)
                .eq(MallRefund::getStatus, MallRefundStatus.PENDING.getCode())));

        Page<MallOrder> orderPage = new Page<>(1, RECENT_MALL_ORDER_LIMIT);
        List<MallOrder> recentOrders = iMallOrderService.page(orderPage, new LambdaQueryWrapper<MallOrder>()
                .eq(MallOrder::getUserId, userId)
                .orderByDesc(MallOrder::getCreateTime)).getRecords();
        vo.setRecentMallOrders(recentOrders.stream().map(this::toRecentMallOrder).collect(Collectors.toList()));

        Page<MallRefund> refundPage = new Page<>(1, RECENT_REFUND_LIMIT);
        List<MallRefund> recentRefunds = iMallRefundService.page(refundPage, new LambdaQueryWrapper<MallRefund>()
                .eq(MallRefund::getUserId, userId)
                .orderByDesc(MallRefund::getCreateTime)).getRecords();
        vo.setRecentRefunds(recentRefunds.stream().map(this::toRecentRefund).collect(Collectors.toList()));

        return Result.success(vo);
    }

    private AdminUserProfileVo.RecentMallOrder toRecentMallOrder(MallOrder order) {
        AdminUserProfileVo.RecentMallOrder item = new AdminUserProfileVo.RecentMallOrder();
        item.setOrderNo(order.getOrderNo());
        item.setGoodsName(order.getGoodsName());
        item.setStatus(order.getStatus());
        item.setCreateTime(order.getCreateTime());
        return item;
    }

    private AdminUserProfileVo.RecentRefund toRecentRefund(MallRefund refund) {
        AdminUserProfileVo.RecentRefund item = new AdminUserProfileVo.RecentRefund();
        item.setRefundNo(refund.getRefundNo());
        item.setGoodsName(refund.getGoodsName());
        item.setStatus(refund.getStatus());
        item.setCreateTime(refund.getCreateTime());
        return item;
    }

    @Override
    public Result<Void> forgetPassword(ForgetPasswordBO forgetPasswordBO) {
        UserEntity userEntity = iUserService.getById(forgetPasswordBO.getUserId());
        if (Objects.isNull(userEntity)) {
            throw new BizException(AppError.USER_NOT_FOUND);
        }

        if (!verifyCodeService.verify(userEntity.getPhone(), forgetPasswordBO.getCode())) {
            throw new BizException(AppError.VERIFY_CODE_ERROR);
        }

        iUserService.update(new UserEntity(), new LambdaUpdateWrapper<UserEntity>()
                .eq(UserEntity::getUserId, forgetPasswordBO.getUserId())
                .set(UserEntity::getPassword, DigestUtils.md5Hex(forgetPasswordBO.getPassword()))
        );

        return Result.success();
    }

    @Override
    public IPage<AdminUserListVo> list(ListUserBO listUserBO) {
        Page<UserEntity> initPage = PageUtil.initPage(listUserBO.getPage(), listUserBO.getLimit());

        QueryWrapper<UserEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(StringUtils.isNotBlank(listUserBO.getPhone()), UserEntity::getPhone, listUserBO.getPhone())
                .eq(StringUtils.isNotBlank(listUserBO.getUsername()), UserEntity::getUserName, listUserBO.getUsername())
                .eq(Objects.nonNull(listUserBO.getStatus()), UserEntity::getStatus, listUserBO.getStatus())
                .eq(Objects.nonNull(listUserBO.getUserType()), UserEntity::getUserType, listUserBO.getUserType())
                .orderByDesc(UserEntity::getCreateTime);

        Page<UserEntity> userPage = iUserService.page(initPage, queryWrapper);
        List<Long> userIds = userPage.getRecords().stream()
                .map(UserEntity::getUserId)
                .collect(Collectors.toList());
        Map<Long, UserInvitePlusCoinSumVo> plusCoinMap = plusCoinService.sumInvitePlusCoinByUserIds(userIds);

        List<AdminUserListVo> voList = userPage.getRecords().stream().map(user -> {
            AdminUserListVo vo = new AdminUserListVo();
            BeanUtils.copyProperties(user, vo);
            UserInvitePlusCoinSumVo sum = plusCoinMap.get(user.getUserId());
            vo.setLevel1PlusCoin(sum != null && sum.getLevel1PlusCoin() != null
                    ? sum.getLevel1PlusCoin() : BigDecimal.ZERO);
            vo.setLevel2PlusCoin(sum != null && sum.getLevel2PlusCoin() != null
                    ? sum.getLevel2PlusCoin() : BigDecimal.ZERO);
            return vo;
        }).collect(Collectors.toList());

        return PageUtil.copyPage(userPage, voList);
    }

    @Override
    public void update(UpdateUserBO updateUserBO) {
        UserEntity userEntity = new UserEntity();
        BeanUtils.copyProperties(updateUserBO, userEntity);
        userEntity.setAvatar(UserAvatarSupport.normalizeForSave(userEntity.getAvatar()));

        iUserService.updateById(userEntity);
    }

    @Override
    public void updateSendMsg(Long userId, UpdateSendMsgBO updateSendMsgBO) {
        if (updateSendMsgBO == null || updateSendMsgBO.getIsSendMsg() == null) {
            throw new BizException("消息通知开关不能为空");
        }
        if (!Objects.equals(updateSendMsgBO.getIsSendMsg(), 1) && !Objects.equals(updateSendMsgBO.getIsSendMsg(), 2)) {
            throw new BizException("消息通知开关仅支持 1 或 2");
        }
        RedisUtil.setCacheObject("user:send_msg:" + userId, updateSendMsgBO.getIsSendMsg());
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void delete(DeleteUserBO deleteUserBO) {
        iUserService.removeById(deleteUserBO.getUserId());

        // 其他需要删除的信息
    }
}
