package com.sqx.app.prize.draw.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.prize.draw.db.mapper.DrawResultMapper;
import com.sqx.app.prize.draw.db.service.IDrawResultService;
import com.sqx.app.prize.draw.domain.entity.DrawResult;
import org.springframework.stereotype.Service;

@Service
public class IDrawResultServiceImpl extends ServiceImpl<DrawResultMapper, DrawResult> implements IDrawResultService {
}
