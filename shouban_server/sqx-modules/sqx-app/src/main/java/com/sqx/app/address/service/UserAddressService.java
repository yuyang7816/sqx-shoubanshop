package com.sqx.app.address.service;

import com.sqx.app.address.domain.bo.UserAddressIdBo;
import com.sqx.app.address.domain.bo.UserAddressSaveBo;
import com.sqx.app.address.domain.bo.UserAddressUpdateBo;
import com.sqx.app.address.domain.entity.UserAddress;
import com.sqx.app.address.domain.vo.UserAddressVo;

import java.util.List;

public interface UserAddressService {
    List<UserAddressVo> list(Long userId);
    UserAddressVo info(Long userId, UserAddressIdBo bo);
    void save(Long userId, UserAddressSaveBo bo);
    void update(Long userId, UserAddressUpdateBo bo);
    void delete(Long userId, UserAddressIdBo bo);
    void setDefault(Long userId, UserAddressIdBo bo);
    UserAddress getOwnedAddress(Long userId, Long addressId);
}
