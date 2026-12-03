package com.sqx.app.coin.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.coin.domain.bo.AdminInvitePlusCoinPageBo;
import com.sqx.app.coin.domain.bo.PlusCoinLedgerPageBo;
import com.sqx.app.coin.domain.vo.AdminInvitePlusCoinVo;
import com.sqx.app.coin.domain.vo.PlusCoinBalanceVo;
import com.sqx.app.coin.domain.vo.PlusCoinLedgerVo;
import com.sqx.app.coin.domain.vo.UserInvitePlusCoinSumVo;

import java.util.List;
import java.util.Map;

public interface PlusCoinService {

    PlusCoinBalanceVo balance(Long userId);

    IPage<PlusCoinLedgerVo> ledgerPage(Long userId, PlusCoinLedgerPageBo bo);

    IPage<PlusCoinLedgerVo> inviteLedgerPage(Long userId, PlusCoinLedgerPageBo bo);

    Map<Long, UserInvitePlusCoinSumVo> sumInvitePlusCoinByUserIds(List<Long> userIds);

    IPage<AdminInvitePlusCoinVo> adminInviteLedgerPage(AdminInvitePlusCoinPageBo bo);
}
