package com.sqx.app.address.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.sqx.app.address.db.service.IUserAddressService;
import com.sqx.app.address.domain.bo.UserAddressIdBo;
import com.sqx.app.address.domain.bo.UserAddressSaveBo;
import com.sqx.app.address.domain.bo.UserAddressUpdateBo;
import com.sqx.app.address.domain.entity.UserAddress;
import com.sqx.app.address.service.impl.UserAddressServiceImpl;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.common.core.exception.BizException;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class UserAddressServiceTest extends BaseUnitTest {

    @InjectMocks
    private UserAddressServiceImpl userAddressService;

    @Mock
    private IUserAddressService iUserAddressService;

    @BeforeClass
    public static void initEntity() {
        initTableInfo(UserAddress.class);
    }

    @Test(expected = BizException.class)
    public void should_throw_when_deleteOtherUserAddress() {
        UserAddress address = new UserAddress();
        address.setId(1L);
        address.setUserId(200L);
        when(iUserAddressService.getById(1L)).thenReturn(address);
        userAddressService.delete(100L, new UserAddressIdBo() {{
            setId(1L);
        }});
    }

    @Test
    public void should_clearOtherDefault_when_setDefault() {
        UserAddress address = new UserAddress();
        address.setId(1L);
        address.setUserId(100L);
        when(iUserAddressService.getById(1L)).thenReturn(address);
        when(iUserAddressService.update(any(Wrapper.class))).thenReturn(true);

        UserAddressIdBo bo = new UserAddressIdBo();
        bo.setId(1L);
        userAddressService.setDefault(100L, bo);

        verify(iUserAddressService, times(2)).update(any(Wrapper.class));
    }

    @Test
    public void should_saveNewAddress_when_idIsNull() {
        UserAddressSaveBo bo = new UserAddressSaveBo();
        bo.setName("张三");
        bo.setPhone("13800138000");
        bo.setDetail("测试地址");
        bo.setIsDefault(1);
        when(iUserAddressService.count(any(Wrapper.class))).thenReturn(0L);
        when(iUserAddressService.saveOrUpdate(any(UserAddress.class))).thenReturn(true);
        when(iUserAddressService.update(any(Wrapper.class))).thenReturn(true);

        userAddressService.save(100L, bo);

        verify(iUserAddressService).update(any(Wrapper.class));
        verify(iUserAddressService).saveOrUpdate(any(UserAddress.class));
    }

    @Test(expected = BizException.class)
    public void should_throw_when_addressLimitExceeded() {
        UserAddressSaveBo bo = new UserAddressSaveBo();
        bo.setName("张三");
        bo.setPhone("13800138000");
        bo.setDetail("测试地址");
        when(iUserAddressService.count(any(Wrapper.class))).thenReturn(10L);

        userAddressService.save(100L, bo);
    }

    @Test
    public void should_updateOwnedAddress() {
        UserAddress existing = new UserAddress();
        existing.setId(1L);
        existing.setUserId(100L);
        when(iUserAddressService.getById(1L)).thenReturn(existing);
        when(iUserAddressService.saveOrUpdate(any(UserAddress.class))).thenReturn(true);

        UserAddressUpdateBo bo = new UserAddressUpdateBo();
        bo.setId(1L);
        bo.setName("王五");
        bo.setPhone("13900139000");
        bo.setDetail("新地址");
        userAddressService.update(100L, bo);

        verify(iUserAddressService).saveOrUpdate(any(UserAddress.class));
    }

    @Test
    public void should_delegateToUpdate_when_saveWithId() {
        UserAddress existing = new UserAddress();
        existing.setId(2L);
        existing.setUserId(100L);
        when(iUserAddressService.getById(2L)).thenReturn(existing);
        when(iUserAddressService.saveOrUpdate(any(UserAddress.class))).thenReturn(true);

        UserAddressSaveBo bo = new UserAddressSaveBo();
        bo.setId(2L);
        bo.setName("赵六");
        bo.setPhone("13700137000");
        bo.setDetail("兼容旧 save 更新");
        userAddressService.save(100L, bo);

        verify(iUserAddressService).saveOrUpdate(any(UserAddress.class));
    }

    @Test
    public void should_returnOwnedAddress() {
        UserAddress address = new UserAddress();
        address.setId(5L);
        address.setUserId(100L);
        address.setName("李四");
        when(iUserAddressService.getById(5L)).thenReturn(address);

        UserAddress result = userAddressService.getOwnedAddress(100L, 5L);
        assertEquals("李四", result.getName());
    }
}
