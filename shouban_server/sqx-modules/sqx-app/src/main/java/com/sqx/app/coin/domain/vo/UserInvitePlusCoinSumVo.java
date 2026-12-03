package com.sqx.app.coin.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UserInvitePlusCoinSumVo {

    private Long userId;

    private BigDecimal level1PlusCoin;

    private BigDecimal level2PlusCoin;
}
