package com.sqx.app.prize.record.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.sqx.app.prize.record.domain.bo.WinRecordPageBo;
import com.sqx.app.prize.record.domain.vo.WinRecordVo;

public interface WinRecordService {

    IPage<WinRecordVo> page(Long userId, WinRecordPageBo bo);
}
