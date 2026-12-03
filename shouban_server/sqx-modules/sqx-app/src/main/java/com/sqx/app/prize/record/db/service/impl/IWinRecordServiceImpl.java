package com.sqx.app.prize.record.db.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.sqx.app.prize.record.db.mapper.WinRecordMapper;
import com.sqx.app.prize.record.db.service.IWinRecordService;
import com.sqx.app.prize.record.domain.entity.WinRecord;
import org.springframework.stereotype.Service;

@Service
public class IWinRecordServiceImpl extends ServiceImpl<WinRecordMapper, WinRecord> implements IWinRecordService {
}
