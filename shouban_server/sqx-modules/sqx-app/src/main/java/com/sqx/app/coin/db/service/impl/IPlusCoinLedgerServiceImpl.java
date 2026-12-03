package com.sqx.app.coin.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.coin.db.mapper.PlusCoinLedgerMapper;
import com.sqx.app.coin.db.service.IPlusCoinLedgerService;
import com.sqx.app.coin.domain.entity.PlusCoinLedger;
import com.sqx.app.coin.domain.vo.UserInvitePlusCoinSumVo;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class IPlusCoinLedgerServiceImpl extends ServiceImpl<PlusCoinLedgerMapper, PlusCoinLedger> implements IPlusCoinLedgerService {

    @Override
    public Map<Long, UserInvitePlusCoinSumVo> sumInvitePlusCoinByUserIds(List<Long> userIds) {
        if (CollectionUtils.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        List<UserInvitePlusCoinSumVo> rows = baseMapper.sumInvitePlusCoinByUserIds(userIds);
        if (CollectionUtils.isEmpty(rows)) {
            return Collections.emptyMap();
        }
        return rows.stream().collect(Collectors.toMap(UserInvitePlusCoinSumVo::getUserId, item -> item, (a, b) -> a));
    }
}
