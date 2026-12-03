package com.sqx.app.wallet.wallet.domain.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WalletRechargeVo {
    private String orderNo;
    private BigDecimal payAmount;
}
