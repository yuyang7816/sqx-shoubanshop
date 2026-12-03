package com.sqx.app.address.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.sqx.app.address.db.service.IUserAddressService;
import com.sqx.app.address.domain.bo.UserAddressIdBo;
import com.sqx.app.address.domain.bo.UserAddressSaveBo;
import com.sqx.app.address.domain.bo.UserAddressUpdateBo;
import com.sqx.app.address.domain.entity.UserAddress;
import com.sqx.app.address.domain.vo.UserAddressVo;
import com.sqx.app.address.service.UserAddressService;
import com.sqx.app.base.enums.AppError;
import com.sqx.common.core.exception.BizException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class UserAddressServiceImpl implements UserAddressService {

    /** 每个用户最多保存的收货地址条数 */
    private static final int MAX_ADDRESS_COUNT = 10;

    @Resource
    private IUserAddressService iUserAddressService;

    @Override
    public List<UserAddressVo> list(Long userId) {
        return iUserAddressService.list(new LambdaQueryWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userId)
                        .orderByDesc(UserAddress::getIsDefault)
                        .orderByDesc(UserAddress::getUpdateTime))
                .stream().map(this::toVo).collect(Collectors.toList());
    }

    @Override
    public UserAddressVo info(Long userId, UserAddressIdBo bo) {
        return toVo(getOwnedAddress(userId, bo.getId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(Long userId, UserAddressSaveBo bo) {
        if (bo.getId() != null) {
            UserAddressUpdateBo updateBo = new UserAddressUpdateBo();
            BeanUtils.copyProperties(bo, updateBo);
            updateBo.setId(bo.getId());
            update(userId, updateBo);
            return;
        }
        assertUnderLimit(userId);
        persistAddress(userId, bo, null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long userId, UserAddressUpdateBo bo) {
        UserAddress existing = getOwnedAddress(userId, bo.getId());
        persistAddress(userId, bo, existing.getId());
    }

    private void persistAddress(Long userId, UserAddressSaveBo bo, Long addressId) {
        if (Objects.equals(bo.getIsDefault(), 1)) {
            clearDefault(userId);
        }
        UserAddress address = new UserAddress();
        BeanUtils.copyProperties(bo, address);
        address.setId(addressId);
        address.setUserId(userId);
        if (address.getIsDefault() == null) {
            address.setIsDefault(0);
        }
        iUserAddressService.saveOrUpdate(address);
    }

    private void assertUnderLimit(Long userId) {
        long count = iUserAddressService.count(new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId));
        if (count >= MAX_ADDRESS_COUNT) {
            throw new BizException(AppError.ADDRESS_LIMIT_EXCEEDED);
        }
    }

    @Override
    public void delete(Long userId, UserAddressIdBo bo) {
        UserAddress address = getOwnedAddress(userId, bo.getId());
        iUserAddressService.removeById(address.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(Long userId, UserAddressIdBo bo) {
        getOwnedAddress(userId, bo.getId());
        clearDefault(userId);
        iUserAddressService.update(new LambdaUpdateWrapper<UserAddress>()
                .eq(UserAddress::getId, bo.getId())
                .set(UserAddress::getIsDefault, 1));
    }

    @Override
    public UserAddress getOwnedAddress(Long userId, Long addressId) {
        UserAddress address = iUserAddressService.getById(addressId);
        if (address == null || !Objects.equals(address.getUserId(), userId)) {
            throw new BizException(AppError.INFO_NOT_FOUND);
        }
        return address;
    }

    private void clearDefault(Long userId) {
        iUserAddressService.update(new LambdaUpdateWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .set(UserAddress::getIsDefault, 0));
    }

    private UserAddressVo toVo(UserAddress address) {
        UserAddressVo vo = new UserAddressVo();
        BeanUtils.copyProperties(address, vo);
        return vo;
    }
}
