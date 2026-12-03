package com.sqx.app.wallet.transaction.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.base.user.domain.entity.UserEntity;
import com.sqx.app.base.user.support.AdminUserQuerySupport;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.bo.UserWalletTransactionInfoBo;
import com.sqx.app.wallet.transaction.domain.bo.UserWalletTransactionPageBo;
import com.sqx.app.wallet.transaction.domain.bo.UserWalletTransactionSaveBo;
import com.sqx.app.wallet.transaction.domain.bo.UserWalletTransactionUpdateBo;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.transaction.domain.vo.UserWalletTransactionVo;
import com.sqx.app.wallet.transaction.service.UserWalletTransactionService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 用户钱包交易记录表 服务实现类
 *
 * @author 西安省钱兄网络科技有限公司
 * @since 2025-08-13 15:12:03
 */
@Service
public class UserWalletTransactionServiceImpl implements UserWalletTransactionService {

    @Resource
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Resource
    private AdminUserQuerySupport adminUserQuerySupport;

    @Override
    public void saveInfo(UserWalletTransactionSaveBo userWalletTransactionSaveBo) {
        UserWalletTransaction userWalletTransaction = new UserWalletTransaction();
        BeanUtils.copyProperties(userWalletTransactionSaveBo, userWalletTransaction);

        iUserWalletTransactionService.save(userWalletTransaction);
    }

    @Override
    public IPage<UserWalletTransactionVo> pageInfo(UserWalletTransactionPageBo userWalletTransactionPageBo) {
        Page<UserWalletTransaction> initPage = PageUtil.initPage(userWalletTransactionPageBo.getPage(), userWalletTransactionPageBo.getLimit());

        AdminUserQuerySupport.UserFilterResult userFilter = adminUserQuerySupport.resolveFilter(
                userWalletTransactionPageBo.getUserId(), userWalletTransactionPageBo.getUserPhone());
        if (userFilter.isEmptyPage()) {
            return PageUtil.copyPage(initPage, Collections.emptyList());
        }

        QueryWrapper<UserWalletTransaction> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(Objects.nonNull(userWalletTransactionPageBo.getStatus()), UserWalletTransaction::getStatus, userWalletTransactionPageBo.getStatus())
                .eq(Objects.nonNull(userWalletTransactionPageBo.getTransactionType()), UserWalletTransaction::getTransactionType, userWalletTransactionPageBo.getTransactionType())
                .orderByDesc(UserWalletTransaction::getCreateTime);
        if (userFilter.getUserIds() != null) {
            queryWrapper.lambda().in(UserWalletTransaction::getUserId, userFilter.getUserIds());
        } else if (userWalletTransactionPageBo.getUserId() != null) {
            queryWrapper.lambda().eq(UserWalletTransaction::getUserId, userWalletTransactionPageBo.getUserId());
        }

        IPage<UserWalletTransaction> iPage = iUserWalletTransactionService.page(initPage, queryWrapper);
        List<UserWalletTransactionVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            Map<Long, UserEntity> userMap = adminUserQuerySupport.loadUserMap(iPage.getRecords(), UserWalletTransaction::getUserId);
            for (UserWalletTransaction record : iPage.getRecords()) {
                UserWalletTransactionVo vo = new UserWalletTransactionVo();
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
    public UserWalletTransactionVo info(UserWalletTransactionInfoBo userWalletTransactionInfoBo) {
        UserWalletTransaction userWalletTransaction = iUserWalletTransactionService.getById(userWalletTransactionInfoBo.getId());
        if (Objects.isNull(userWalletTransaction)) {
            throw new BizException("信息不存在");
        }

        UserWalletTransactionVo vo = new UserWalletTransactionVo();
        BeanUtils.copyProperties(userWalletTransaction, vo);
        return vo;
    }

    @Override
    public void updateInfo(UserWalletTransactionUpdateBo userWalletTransactionUpdateBo) {
        UserWalletTransaction userWalletTransaction = new UserWalletTransaction();
        BeanUtils.copyProperties(userWalletTransactionUpdateBo, userWalletTransaction);

        iUserWalletTransactionService.updateById(userWalletTransaction);
    }

    @Override
    public void delete(UserWalletTransactionInfoBo userWalletTransactionInfoBo) {
        iUserWalletTransactionService.removeById(userWalletTransactionInfoBo.getId());
    }
}
