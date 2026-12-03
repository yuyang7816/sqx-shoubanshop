package com.sqx.app.prize.fan.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.prize.fan.db.mapper.PrizeFanDrawTierMapper;
import com.sqx.app.prize.fan.db.service.IPrizeFanDrawTierService;
import com.sqx.app.prize.fan.domain.entity.PrizeFanDrawTier;
import org.springframework.stereotype.Service;

@Service
public class IPrizeFanDrawTierServiceImpl extends ServiceImpl<PrizeFanDrawTierMapper, PrizeFanDrawTier>
        implements IPrizeFanDrawTierService {
}
