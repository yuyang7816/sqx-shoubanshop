package com.sqx.app.prize.fan.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.prize.fan.db.mapper.PrizeFanBoxMapper;
import com.sqx.app.prize.fan.db.service.IPrizeFanBoxService;
import com.sqx.app.prize.fan.domain.entity.PrizeFanBox;
import org.springframework.stereotype.Service;

@Service
public class IPrizeFanBoxServiceImpl extends ServiceImpl<PrizeFanBoxMapper, PrizeFanBox> implements IPrizeFanBoxService {
}
