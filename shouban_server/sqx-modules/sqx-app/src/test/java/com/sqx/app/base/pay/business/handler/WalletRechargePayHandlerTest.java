package com.sqx.app.base.pay.business.handler;

import com.sqx.app.base.pay.domain.BusinessParam;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.app.wallet.transaction.db.service.IUserWalletTransactionService;
import com.sqx.app.wallet.transaction.domain.entity.UserWalletTransaction;
import com.sqx.app.wallet.wallet.db.service.IUserWalletService;
import com.sqx.common.core.exception.BizException;
import com.sqx.common.shiro.utils.UserContextHolder;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class WalletRechargePayHandlerTest extends BaseUnitTest {

    @InjectMocks
    private WalletRechargePayHandler walletRechargePayHandler;

    @Mock
    private IUserWalletTransactionService iUserWalletTransactionService;
    @Mock
    private IUserWalletService iUserWalletService;

    @After
    public void tearDown() {
        UserContextHolder.clear();
    }

    @Test
    public void should_creditWallet_when_paymentSuccess() {
        UserWalletTransaction pending = pendingTransaction("WR202608111234567", 100L, new BigDecimal("50"));
        when(iUserWalletTransactionService.getOne(any())).thenReturn(pending);

        walletRechargePayHandler.onPaymentSuccess("wx", "WR202608111234567", "tx1");

        verify(iUserWalletService).incr(100L, new BigDecimal("50"));
        ArgumentCaptor<UserWalletTransaction> captor = ArgumentCaptor.forClass(UserWalletTransaction.class);
        verify(iUserWalletTransactionService).updateById(captor.capture());
        assertEquals(Integer.valueOf(2), captor.getValue().getStatus());
    }

    @Test
    public void should_reject_when_userMismatch() {
        UserContextHolder.setAppUserId(200L);
        UserWalletTransaction pending = pendingTransaction("WR202608111234567", 100L, new BigDecimal("50"));
        when(iUserWalletTransactionService.getOne(any())).thenReturn(pending);

        BusinessParam param = new BusinessParam();
        param.setOrderNo("WR202608111234567");
        param.setAmount(new BigDecimal("50"));

        assertThrows(BizException.class, () -> walletRechargePayHandler.validateBeforePay(param));
    }

    @Test
    public void should_idempotentSkip_when_alreadyProcessed() {
        when(iUserWalletTransactionService.getOne(any())).thenReturn(null);

        walletRechargePayHandler.onPaymentSuccess("wx", "WR202608111234567", "tx1");

        verify(iUserWalletService, never()).incr(anyLong(), any());
        verify(iUserWalletTransactionService, never()).updateById(any());
    }

    private UserWalletTransaction pendingTransaction(String orderNo, Long userId, BigDecimal amount) {
        UserWalletTransaction transaction = new UserWalletTransaction();
        transaction.setUserId(userId);
        transaction.setAmount(amount);
        transaction.setTransactionType(1);
        transaction.setStatus(1);
        transaction.setExtraData(orderNo);
        return transaction;
    }
}
