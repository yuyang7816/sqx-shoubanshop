package com.sqx.app.coin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.coin.db.service.IPlusCoinLedgerService;
import com.sqx.app.coin.db.service.IUserPlusCoinService;
import com.sqx.app.coin.domain.bo.PlusCoinLedgerPageBo;
import com.sqx.app.coin.domain.entity.PlusCoinLedger;
import com.sqx.app.coin.domain.entity.UserPlusCoin;
import com.sqx.app.coin.domain.vo.PlusCoinLedgerVo;
import com.sqx.app.coin.service.impl.PlusCoinServiceImpl;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.app.welfare.support.WelfareRewardGranter;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class PlusCoinServiceTest extends BaseUnitTest {

    @InjectMocks
    private PlusCoinServiceImpl plusCoinService;

    @Mock
    private IUserPlusCoinService iUserPlusCoinService;
    @Mock
    private IPlusCoinLedgerService iPlusCoinLedgerService;

    @BeforeClass
    public static void initEntity() {
        initTableInfo(UserPlusCoin.class, PlusCoinLedger.class);
    }

    @Test
    public void should_returnZeroBalance_when_accountMissing() {
        when(iUserPlusCoinService.getOne(any())).thenReturn(null);
        assertEquals(BigDecimal.ZERO, plusCoinService.balance(100L).getBalance());
        assertEquals(BigDecimal.ZERO, plusCoinService.balance(100L).getTotalIncome());
    }

    @Test
    public void should_returnBalance_when_accountExists() {
        UserPlusCoin account = new UserPlusCoin();
        account.setBalance(new BigDecimal("188"));
        account.setTotalIncome(new BigDecimal("200"));
        account.setTotalExpense(new BigDecimal("12"));
        when(iUserPlusCoinService.getOne(any())).thenReturn(account);

        assertEquals(new BigDecimal("188"), plusCoinService.balance(100L).getBalance());
        assertEquals(new BigDecimal("200"), plusCoinService.balance(100L).getTotalIncome());
        assertEquals(new BigDecimal("12"), plusCoinService.balance(100L).getTotalExpense());
    }

    @Test
    public void should_returnEmptyLedgerPage_when_noRecords() {
        when(iPlusCoinLedgerService.page(any(), any())).thenReturn(new Page<>());
        PlusCoinLedgerPageBo bo = new PlusCoinLedgerPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        assertEquals(0, plusCoinService.ledgerPage(100L, bo).getRecords().size());
    }

    @Test
    public void should_returnLedgerRecords_when_exists() {
        PlusCoinLedger ledger = new PlusCoinLedger();
        ledger.setUserId(100L);
        ledger.setAmount(new BigDecimal("50"));
        ledger.setBizType(WelfareRewardGranter.BIZ_TASK);
        ledger.setRemark("任务奖励");

        Page<PlusCoinLedger> page = new Page<>(1, 10);
        page.setRecords(Collections.singletonList(ledger));
        page.setTotal(1);
        when(iPlusCoinLedgerService.page(any(), any())).thenReturn(page);

        PlusCoinLedgerPageBo bo = new PlusCoinLedgerPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        IPage<PlusCoinLedgerVo> result = plusCoinService.ledgerPage(100L, bo);

        assertEquals(1, result.getRecords().size());
        assertEquals(new BigDecimal("50"), result.getRecords().get(0).getAmount());
    }

    @Test
    public void should_returnInviteLedgerPage_when_inviteRecordsExist() {
        PlusCoinLedger ledger = new PlusCoinLedger();
        ledger.setUserId(100L);
        ledger.setAmount(new BigDecimal("20"));
        ledger.setBizType(WelfareRewardGranter.BIZ_INVITE);

        Page<PlusCoinLedger> page = new Page<>(1, 10);
        page.setRecords(Collections.singletonList(ledger));
        page.setTotal(1);
        when(iPlusCoinLedgerService.page(any(), any())).thenReturn(page);

        PlusCoinLedgerPageBo bo = new PlusCoinLedgerPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        IPage<PlusCoinLedgerVo> result = plusCoinService.inviteLedgerPage(100L, bo);

        assertEquals(1, result.getRecords().size());
        assertEquals(new BigDecimal("20"), result.getRecords().get(0).getAmount());
    }

    @Test
    public void should_returnEmptyInviteLedger_when_noRecords() {
        when(iPlusCoinLedgerService.page(any(), any())).thenReturn(new Page<>());
        PlusCoinLedgerPageBo bo = new PlusCoinLedgerPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        assertEquals(0, plusCoinService.inviteLedgerPage(100L, bo).getRecords().size());
    }
}
