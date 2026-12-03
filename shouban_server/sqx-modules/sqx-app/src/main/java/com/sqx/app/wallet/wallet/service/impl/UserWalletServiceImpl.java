package com.sqx.app.wallet.wallet.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.support.AdminUserQuerySupport;
import com.sqx.app.base.pay.business.handler.PayBusinessHandler;
import com.sqx.app.base.pay.domain.BusinessParam;
import com.sqx.app.base.pay.enums.BusinessType;
import com.sqx.app.cabinet.delivery.db.service.IDeliveryApplyService;
import com.sqx.app.cabinet.delivery.domain.entity.DeliveryApply;
import com.sqx.app.mall.order.db.service.IMallOrderService;
import com.sqx.app.mall.order.domain.entity.MallOrder;
import com.sqx.app.prize.draw.db.service.IDrawOrderService;
import com.sqx.app.prize.draw.domain.entity.DrawOrder;
import com.sqx.app.referral.withdraw.db.service.IWithdrawRecordService;
import com.sqx.app.referral.withdraw.domain.entity.WithdrawRecord;
import com.sqx.app.referral.withdraw.domain.entity.WithdrawalAccount;
import com.sqx.app.referral.withdraw.service.WithdrawalAccountService;
import com.sqx.app.referral.withdraw.support.WithdrawConfigSupport;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.bo.UserWalletTransactionPageBo;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.transaction.domain.vo.UserWalletTransactionVo;
import com.sqx.app.wallet.transaction.service.UserWalletTransactionService;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.app.wallet.wallet.domain.bo.*;
import com.sqx.app.wallet.wallet.domain.entity.UserWallet;
import com.sqx.app.wallet.wallet.domain.vo.UserWalletVo;
import com.sqx.app.wallet.wallet.domain.vo.WalletRechargeVo;
import com.sqx.app.wallet.wallet.enums.Operator;
import com.sqx.app.wallet.wallet.service.UserWalletService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.core.utils.GenUtil;
import com.sqx.common.mybatis.utils.PageUtil;
import com.sqx.common.shiro.utils.UserContextHolder;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 用户钱包主表 服务实现类
 *
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-13 15:09:58
 */
@Slf4j
@Service
public class UserWalletServiceImpl implements UserWalletService {

    @Resource
    private IUserWalletService iUserWalletService;
    @Resource
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Resource
    private UserWalletTransactionService userWalletTransactionService;
    @Resource
    private List<PayBusinessHandler> payBusinessHandlers;
    @Resource
    private WithdrawalAccountService withdrawalAccountService;
    @Resource
    private IWithdrawRecordService iWithdrawRecordService;
    @Resource
    private IMallOrderService iMallOrderService;
    @Resource
    private IDrawOrderService iDrawOrderService;
    @Resource
    private IDeliveryApplyService iDeliveryApplyService;
    @Resource
    private WithdrawConfigSupport withdrawConfigSupport;
    @Resource
    private AdminUserQuerySupport adminUserQuerySupport;

    @Override
    public void saveInfo(UserWalletSaveBo userWalletSaveBo) {
        UserWallet userWallet = new UserWallet();
        BeanUtils.copyProperties(userWalletSaveBo, userWallet);
        iUserWalletService.save(userWallet);
    }

    @Override
    public IPage<UserWalletVo> pageInfo(UserWalletPageBo userWalletPageBo) {
        Page<UserWallet> initPage = PageUtil.initPage(userWalletPageBo.getPage(), userWalletPageBo.getLimit());

        AdminUserQuerySupport.UserFilterResult userFilter = adminUserQuerySupport.resolveFilter(
                userWalletPageBo.getUserId(), userWalletPageBo.getUserPhone());
        if (userFilter.isEmptyPage()) {
            return PageUtil.copyPage(initPage, Collections.emptyList());
        }

        QueryWrapper<UserWallet> queryWrapper = new QueryWrapper<>();
        if (userFilter.getUserIds() != null) {
            queryWrapper.lambda().in(UserWallet::getUserId, userFilter.getUserIds());
        }
        queryWrapper.lambda().orderByDesc(UserWallet::getCreateTime);
        IPage<UserWallet> iPage = iUserWalletService.page(initPage, queryWrapper);
        List<UserWalletVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            Map<Long, UserEntity> userMap = adminUserQuerySupport.loadUserMap(iPage.getRecords(), UserWallet::getUserId);
            for (UserWallet record : iPage.getRecords()) {
                UserWalletVo vo = new UserWalletVo();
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
    public UserWalletVo info(UserWalletInfoBo userWalletInfoBo) {
        UserWallet userWallet = iUserWalletService.getById(userWalletInfoBo.getId());
        if (Objects.isNull(userWallet)) {
            throw new BizException("信息不存在");
        }
        UserWalletVo vo = new UserWalletVo();
        BeanUtils.copyProperties(userWallet, vo);
        return vo;
    }

    @Override
    public void updateInfo(UserWalletUpdateBo userWalletUpdateBo) {
        UserWallet userWallet = new UserWallet();
        BeanUtils.copyProperties(userWalletUpdateBo, userWallet);
        iUserWalletService.updateById(userWallet);
    }

    @Override
    public void delete(UserWalletInfoBo userWalletInfoBo) {
        iUserWalletService.removeById(userWalletInfoBo.getId());
    }

    @Override
    public UserWalletVo wallet() {
        Long userId = UserContextHolder.getAppUserId();
        ensureWalletExists(userId);
        UserWallet userWallet = requireWallet(userId);
        UserWalletVo vo = new UserWalletVo();
        BeanUtils.copyProperties(userWallet, vo);
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAmount(UserWalletUpdateAmountBo userWalletUpdateAmountBo) {
        Long userId = userWalletUpdateAmountBo.getUserId();
        BigDecimal amount = userWalletUpdateAmountBo.getAmount();
        if (userId == null || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BizException("参数无效");
        }
        ensureWalletExists(userId);
        if (Objects.equals(Operator.INCR.getValue(), userWalletUpdateAmountBo.getOperator())) {
            if (iUserWalletService.incr(userId, amount) <= 0) {
                throw new BizException("增加余额失败");
            }
            recordTransaction(userWalletUpdateAmountBo, 1, "管理员增加余额",
                    String.format("管理员增加余额: %s", amount));
            return;
        }
        if (Objects.equals(Operator.DECR.getValue(), userWalletUpdateAmountBo.getOperator())) {
            if (iUserWalletService.decr(userId, amount) <= 0) {
                throw new BizException("余额不足或扣减失败");
            }
            recordTransaction(userWalletUpdateAmountBo, 2, "管理员扣除余额",
                    String.format("管理员扣除余额: %s", amount));
            return;
        }
        log.error("不支持的操作: [{}]", userWalletUpdateAmountBo.getOperator());
        throw new BizException("不支持的操作");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public WalletRechargeVo createRecharge(UserWalletRechargeBo bo) {
        Long userId = UserContextHolder.getAppUserId();
        ensureWalletExists(userId);
        String orderNo = "WR" + GenUtil.genOrderNo();
        UserWalletTransaction pending = new UserWalletTransaction();
        pending.setUserId(userId);
        pending.setAmount(bo.getAmount());
        pending.setTransactionType(1);
        pending.setDirection(1);
        pending.setStatus(1);
        pending.setTitle("余额充值");
        pending.setDescription("待支付充值");
        pending.setExtraData(orderNo);
        iUserWalletTransactionService.save(pending);
        WalletRechargeVo vo = new WalletRechargeVo();
        vo.setOrderNo(orderNo);
        vo.setPayAmount(bo.getAmount());
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void payWithBalance(UserWalletPayBalanceBo bo) {
        Long userId = UserContextHolder.getAppUserId();
        ensureWalletExists(userId);
        UserWallet wallet = requireWallet(userId);
        BusinessType businessType = BusinessType.fromCode(bo.getBusinessType());
        if (businessType == BusinessType.WALLET_RECHARGE) {
            throw new BizException("余额充值不支持余额支付");
        }
        PayBusinessHandler handler = payBusinessHandlers.stream()
                .filter(item -> item.businessType() == businessType)
                .findFirst()
                .orElseThrow(() -> new BizException("不支持的业务类型"));
        BigDecimal payAmount = resolvePayAmount(bo.getOrderNo(), businessType);
        if (payAmount == null || payAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new BizException("订单金额异常");
        }
        BigDecimal walletAmount = wallet.getAmount() == null ? BigDecimal.ZERO : wallet.getAmount();
        if (walletAmount.compareTo(payAmount) < 0) {
            throw new BizException("余额不足");
        }
        BusinessParam param = new BusinessParam();
        param.setOrderNo(bo.getOrderNo());
        param.setBusinessType(bo.getBusinessType());
        param.setUserId(userId);
        param.setAmount(payAmount);
        handler.validateBeforePay(param);
        if (iUserWalletService.decr(userId, payAmount) <= 0) {
            throw new BizException("余额不足");
        }
        Long bizId = resolveBizId(bo.getOrderNo(), businessType);
        saveWalletTransaction(userId, payAmount, 2, 2, 2, "余额支付", bo.getOrderNo(), bo.getBusinessType(), bizId);
        handler.onPaymentSuccess("balance", bo.getOrderNo(), "BAL" + GenUtil.genOrderNo());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyWithdraw(UserWalletWithdrawBo bo) {
        Long userId = UserContextHolder.getAppUserId();
        UserWallet wallet = requireWallet(userId);
        if (wallet.getAmount().compareTo(bo.getAmount()) < 0) {
            throw new BizException("余额不足");
        }
        WithdrawalAccount account = withdrawalAccountService.getUserWithdrawalAccount(userId, bo.getAccountType());
        if (account == null) {
            throw new BizException("请先绑定提现账户");
        }
        WithdrawConfigSupport.WithdrawAmountResult amountResult = withdrawConfigSupport.validateAndCalculate(bo.getAmount());
        iUserWalletService.decr(userId, bo.getAmount());
        WithdrawRecord record = new WithdrawRecord();
        record.setUserId(userId);
        record.setAmount(bo.getAmount());
        record.setActualAmount(amountResult.getActualAmount());
        record.setServiceFee(amountResult.getServiceFee());
        record.setAccountType(bo.getAccountType());
        record.setStatus(1);
        iWithdrawRecordService.save(record);
        saveWalletTransaction(userId, bo.getAmount(), 2, 2, 2, "余额提现",
                String.valueOf(record.getId()), "withdraw", record.getId());
    }

    @Override
    public IPage<UserWalletTransactionVo> myTransactions(UserWalletTransactionPageBo bo) {
        bo.setUserId(UserContextHolder.getAppUserId());
        return userWalletTransactionService.pageInfo(bo);
    }

    private UserWallet requireWallet(Long userId) {
        UserWallet wallet = iUserWalletService.getOne(new LambdaQueryWrapper<UserWallet>()
                .eq(UserWallet::getUserId, userId)
                .last("limit 1"));
        if (wallet == null) {
            throw new BizException("钱包不存在");
        }
        return wallet;
    }

    private void ensureWalletExists(Long userId) {
        UserWallet wallet = iUserWalletService.getOne(new LambdaQueryWrapper<UserWallet>()
                .eq(UserWallet::getUserId, userId)
                .last("limit 1"));
        if (wallet != null) {
            return;
        }
        UserWallet newWallet = new UserWallet();
        newWallet.setUserId(userId);
        newWallet.setAmount(BigDecimal.ZERO);
        iUserWalletService.save(newWallet);
    }

    private BigDecimal resolvePayAmount(String orderNo, BusinessType businessType) {
        switch (businessType) {
            case MALL_ORDER:
                MallOrder mallOrder = iMallOrderService.getByOrderNo(orderNo);
                if (mallOrder == null) {
                    throw new BizException("订单不存在");
                }
                return mallOrder.getPayAmount();
            case DRAW_ORDER:
                DrawOrder drawOrder = iDrawOrderService.getByOrderNo(orderNo);
                if (drawOrder == null) {
                    throw new BizException("订单不存在");
                }
                return drawOrder.getPayAmount();
            case DELIVERY_FREIGHT:
                DeliveryApply apply = iDeliveryApplyService.getByApplyNo(orderNo);
                if (apply == null) {
                    throw new BizException("发货申请不存在");
                }
                return apply.getCashPayAmount() != null ? apply.getCashPayAmount() : apply.getFreightAmount();
            default:
                throw new BizException("不支持余额支付");
        }
    }

    private Long resolveBizId(String orderNo, BusinessType businessType) {
        switch (businessType) {
            case MALL_ORDER:
                MallOrder mallOrder = iMallOrderService.getByOrderNo(orderNo);
                return mallOrder == null ? null : mallOrder.getId();
            case DRAW_ORDER:
                DrawOrder drawOrder = iDrawOrderService.getByOrderNo(orderNo);
                return drawOrder == null ? null : drawOrder.getId();
            case DELIVERY_FREIGHT:
                DeliveryApply apply = iDeliveryApplyService.getByApplyNo(orderNo);
                return apply == null ? null : apply.getId();
            default:
                return null;
        }
    }

    private void saveWalletTransaction(Long userId, BigDecimal amount, int transactionType, int direction,
                                       int status, String title, String bizRef, String bizType, Long bizId) {
        UserWalletTransaction transaction = new UserWalletTransaction();
        transaction.setUserId(userId);
        transaction.setAmount(amount);
        transaction.setTransactionType(transactionType);
        transaction.setDirection(direction);
        transaction.setStatus(status);
        transaction.setTitle(title);
        transaction.setDescription(title);
        transaction.setBizType(2);
        transaction.setBizId(bizId);
        transaction.setExtraData(String.format("{\"ref\":\"%s\",\"bizType\":\"%s\"}", bizRef, bizType));
        try {
            iUserWalletTransactionService.save(transaction);
        } catch (Exception e) {
            log.warn("保存余额支付流水失败，不影响支付结果: userId={}, ref={}", userId, bizRef, e);
        }
    }

    private void recordTransaction(UserWalletUpdateAmountBo bo, int direction, String title, String description) {
        UserWalletTransaction transaction = new UserWalletTransaction();
        transaction.setUserId(bo.getUserId());
        transaction.setAmount(bo.getAmount());
        transaction.setTransactionType(5);
        transaction.setStatus(2);
        transaction.setDirection(direction);
        transaction.setTitle(title);
        transaction.setDescription(description);
        try {
            iUserWalletTransactionService.save(transaction);
        } catch (Exception e) {
            log.warn("保存交易记录失败，用户ID: {}, 金额: {}", bo.getUserId(), bo.getAmount(), e);
        }
    }
}
