package com.sqx.app.prize.record.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sqx.app.prize.record.db.service.IWinRecordService;
import com.sqx.app.prize.record.domain.bo.WinRecordPageBo;
import com.sqx.app.prize.record.domain.entity.WinRecord;
import com.sqx.app.prize.record.domain.vo.WinRecordVo;
import com.sqx.app.prize.record.enums.WinRecordSource;
import com.sqx.app.prize.record.service.impl.WinRecordServiceImpl;
import com.sqx.app.support.BaseUnitTest;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class WinRecordServiceTest extends BaseUnitTest {

    @InjectMocks
    private WinRecordServiceImpl winRecordService;

    @Mock
    private IWinRecordService iWinRecordService;

    @Test
    public void should_pageWinRecords_withSourceName() {
        WinRecord record = new WinRecord();
        record.setId(1L);
        record.setSource(WinRecordSource.PLUS.getCode());
        record.setPrizeName("测试奖品");

        Page<WinRecord> page = new Page<>(1, 10, 1);
        page.setRecords(Collections.singletonList(record));
        when(iWinRecordService.page(any(), any())).thenReturn(page);

        WinRecordPageBo bo = new WinRecordPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        IPage<WinRecordVo> result = winRecordService.page(1L, bo);

        assertEquals(1, result.getRecords().size());
        assertEquals("PLUS赏", result.getRecords().get(0).getSourceName());
        assertEquals("测试奖品", result.getRecords().get(0).getPrizeName());
    }

    @Test
    public void should_filterBySource_when_provided() {
        Page<WinRecord> page = new Page<>(1, 10, 0);
        page.setRecords(Collections.emptyList());
        when(iWinRecordService.page(any(), any())).thenReturn(page);

        WinRecordPageBo bo = new WinRecordPageBo();
        bo.setPage(1L);
        bo.setLimit(10L);
        bo.setSource(WinRecordSource.FAN.getCode());
        IPage<WinRecordVo> result = winRecordService.page(1L, bo);

        assertEquals(0, result.getRecords().size());
    }
}
