package com.sqx.app.coin.service;

import com.sqx.app.coin.domain.bo.PlusCoinExchangeCouponBo;
import com.sqx.app.coin.domain.bo.PlusCoinExchangeTurntableBo;
import com.sqx.app.coin.domain.vo.PlusCoinExchangeConfigVo;
import com.sqx.app.coin.domain.vo.PlusCoinExchangeTurntableVo;
import com.sqx.app.coupon.domain.vo.UserCouponVo;

public interface PlusCoinExchangeService {

    PlusCoinExchangeConfigVo config(Long userId);

    UserCouponVo exchangeCoupon(Long userId, PlusCoinExchangeCouponBo bo);

    PlusCoinExchangeTurntableVo exchangeTurntable(Long userId, PlusCoinExchangeTurntableBo bo);
}
