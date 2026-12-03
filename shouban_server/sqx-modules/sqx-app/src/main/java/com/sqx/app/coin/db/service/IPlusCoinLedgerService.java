package com.sqx.app.coin.db.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.sqx.app.coin.domain.entity.PlusCoinLedger;
import com.sqx.app.coin.domain.vo.UserInvitePlusCoinSumVo;

import java.util.List;
import java.util.Map;

public interface IPlusCoinLedgerService extends IService<PlusCoinLedger> {

    Map<Long, UserInvitePlusCoinSumVo> sumInvitePlusCoinByUserIds(List<Long> userIds);
}
