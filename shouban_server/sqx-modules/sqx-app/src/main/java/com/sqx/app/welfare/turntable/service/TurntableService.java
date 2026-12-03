package com.sqx.app.welfare.turntable.service;

import com.sqx.app.welfare.turntable.domain.vo.TurntableDrawResultVo;
import com.sqx.app.welfare.turntable.domain.vo.TurntablePrizeVo;

import java.util.List;
import java.util.Map;

public interface TurntableService {

    List<TurntablePrizeVo> prizes(int turntableType);

    Map<String, Long> chance(Long userId, int turntableType);

    TurntableDrawResultVo draw(Long userId, int turntableType);
}
