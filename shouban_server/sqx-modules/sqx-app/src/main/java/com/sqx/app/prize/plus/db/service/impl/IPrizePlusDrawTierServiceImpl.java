package com.sqx.app.prize.plus.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.prize.plus.db.mapper.PrizePlusDrawTierMapper;
import com.sqx.app.prize.plus.db.service.IPrizePlusDrawTierService;
import com.sqx.app.prize.plus.domain.entity.PrizePlusDrawTier;
import org.springframework.stereotype.Service;

@Service
public class IPrizePlusDrawTierServiceImpl extends ServiceImpl<PrizePlusDrawTierMapper, PrizePlusDrawTier>
        implements IPrizePlusDrawTierService {
}
