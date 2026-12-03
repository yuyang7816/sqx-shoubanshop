package com.sqx.app.prize.record.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.prize.record.db.service.IWinRecordService;
import com.sqx.app.prize.record.domain.bo.WinRecordPageBo;
import com.sqx.app.prize.record.domain.entity.WinRecord;
import com.sqx.app.prize.record.domain.vo.WinRecordVo;
import com.sqx.app.prize.record.enums.WinRecordSource;
import com.sqx.app.prize.record.service.WinRecordService;
import com.sqx.common.mybatis.utils.PageUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class WinRecordServiceImpl implements WinRecordService {

    @Resource
    private IWinRecordService iWinRecordService;

    @Override
    public IPage<WinRecordVo> page(Long userId, WinRecordPageBo bo) {
        Page<WinRecord> page = PageUtil.initPage(bo.getPage(), bo.getLimit());
        LambdaQueryWrapper<WinRecord> wrapper = new LambdaQueryWrapper<WinRecord>()
                .eq(WinRecord::getUserId, userId)
                .orderByDesc(WinRecord::getCreateTime);
        if (bo.getSource() != null) {
            wrapper.eq(WinRecord::getSource, bo.getSource());
        }
        IPage<WinRecord> iPage = iWinRecordService.page(page, wrapper);
        List<WinRecordVo> voList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(iPage.getRecords())) {
            for (WinRecord record : iPage.getRecords()) {
                voList.add(toVo(record));
            }
        }
        return PageUtil.copyPage(iPage, voList);
    }

    private WinRecordVo toVo(WinRecord record) {
        WinRecordVo vo = new WinRecordVo();
        BeanUtils.copyProperties(record, vo);
        WinRecordSource source = WinRecordSource.fromCode(record.getSource());
        if (source != null) {
            vo.setSourceName(source.getDesc());
        }
        return vo;
    }
}
