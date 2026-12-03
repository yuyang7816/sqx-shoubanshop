package com.sqx.app.prize.fan.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.prize.fan.db.mapper.PrizeFanPackMapper;
import com.sqx.app.prize.fan.db.service.IPrizeFanPackService;
import com.sqx.app.prize.fan.domain.entity.PrizeFanPack;
import org.springframework.stereotype.Service;

@Service
public class IPrizeFanPackServiceImpl extends ServiceImpl<PrizeFanPackMapper, PrizeFanPack> implements IPrizeFanPackService {
}
