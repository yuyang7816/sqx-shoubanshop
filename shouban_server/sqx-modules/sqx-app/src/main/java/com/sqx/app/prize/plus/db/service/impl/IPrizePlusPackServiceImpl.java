package com.sqx.app.prize.plus.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.prize.plus.db.mapper.PrizePlusPackMapper;
import com.sqx.app.prize.plus.db.service.IPrizePlusPackService;
import com.sqx.app.prize.plus.domain.entity.PrizePlusPack;
import org.springframework.stereotype.Service;

@Service
public class IPrizePlusPackServiceImpl extends ServiceImpl<PrizePlusPackMapper, PrizePlusPack> implements IPrizePlusPackService {
}
