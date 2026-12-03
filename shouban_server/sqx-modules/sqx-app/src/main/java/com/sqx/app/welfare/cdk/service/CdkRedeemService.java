package com.sqx.app.welfare.cdk.service;

import com.sqx.app.welfare.cdk.domain.bo.CdkRedeemBo;
import com.sqx.app.welfare.cdk.domain.vo.CdkRedeemVo;

public interface CdkRedeemService {

    CdkRedeemVo redeem(Long userId, CdkRedeemBo bo);
}
