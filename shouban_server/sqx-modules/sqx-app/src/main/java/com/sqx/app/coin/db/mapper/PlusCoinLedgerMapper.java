package com.sqx.app.coin.db.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.sqx.app.coin.domain.entity.PlusCoinLedger;
import com.sqx.app.coin.domain.vo.UserInvitePlusCoinSumVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PlusCoinLedgerMapper extends BaseMapper<PlusCoinLedger> {

    List<UserInvitePlusCoinSumVo> sumInvitePlusCoinByUserIds(@Param("userIds") List<Long> userIds);
}
