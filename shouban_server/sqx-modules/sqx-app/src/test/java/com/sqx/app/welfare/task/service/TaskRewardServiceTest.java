package com.sqx.app.welfare.task.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.welfare.support.WelfareRewardGranter;
import com.sqx.app.welfare.task.db.service.IWelfareTaskService;
import com.sqx.app.welfare.task.db.service.IWelfareUserTaskService;
import com.sqx.app.welfare.task.domain.bo.WelfareTaskClaimBo;
import com.sqx.app.welfare.task.domain.bo.WelfareTaskListBo;
import com.sqx.app.welfare.task.domain.bo.WelfareTaskReportBo;
import com.sqx.app.welfare.task.domain.entity.WelfareTask;
import com.sqx.app.welfare.task.domain.entity.WelfareUserTask;
import com.sqx.app.welfare.task.domain.vo.WelfareTaskVo;
import com.sqx.app.welfare.task.service.impl.WelfareTaskServiceImpl;
import com.sqx.app.support.BaseUnitTest;
import com.sqx.common.core.exception.BizException;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 福利任务奖励单元测试（覆盖 {@link WelfareTaskServiceImpl} 上报/领取链路）。
 */
@RunWith(MockitoJUnitRunner.class)
public class TaskRewardServiceTest extends BaseUnitTest {

    @InjectMocks
    private WelfareTaskServiceImpl welfareTaskService;

    @Mock
    private IWelfareTaskService iWelfareTaskService;
    @Mock
    private IWelfareUserTaskService iWelfareUserTaskService;
    @Mock
    private WelfareRewardGranter welfareRewardGranter;

    @BeforeClass
    public static void initEntity() {
        initTableInfo(WelfareTask.class, WelfareUserTask.class);
    }

    @Test
    public void should_listTasks_when_userHasNoTodayRecord() {
        WelfareTask task = buildTask(1L, "FIRST_MALL_ORDER");
        when(iWelfareTaskService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(task));
        when(iWelfareUserTaskService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        List<WelfareTaskVo> list = welfareTaskService.list(100L, new WelfareTaskListBo());

        assertEquals(1, list.size());
        verify(iWelfareUserTaskService).save(any(WelfareUserTask.class));
    }

    @Test
    public void should_listTasks_when_userTaskExists() {
        WelfareTask task = buildTask(1L, "DAILY_PLUS_DRAW");
        WelfareUserTask userTask = buildUserTask(10L, 100L, 1L, 0);
        when(iWelfareTaskService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(task));
        when(iWelfareUserTaskService.list(any(LambdaQueryWrapper.class))).thenReturn(Collections.singletonList(userTask));

        List<WelfareTaskVo> list = welfareTaskService.list(100L, new WelfareTaskListBo());

        assertEquals(1, list.size());
        assertEquals(Integer.valueOf(0), list.get(0).getStatus());
        verify(iWelfareUserTaskService, never()).save(any());
    }

    @Test
    public void should_reportTask_when_newUserTask() {
        WelfareTask task = buildTask(1L, "FIRST_MALL_ORDER");
        when(iWelfareTaskService.getOne(any(LambdaQueryWrapper.class))).thenReturn(task);
        when(iWelfareUserTaskService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        WelfareTaskReportBo bo = new WelfareTaskReportBo();
        bo.setTaskCode("FIRST_MALL_ORDER");
        welfareTaskService.report(100L, bo);

        verify(iWelfareUserTaskService).save(any(WelfareUserTask.class));
    }

    @Test
    public void should_skipReport_when_alreadyClaimable() {
        WelfareTask task = buildTask(1L, "FIRST_MALL_ORDER");
        WelfareUserTask userTask = buildUserTask(10L, 100L, 1L, 1);
        when(iWelfareTaskService.getOne(any(LambdaQueryWrapper.class))).thenReturn(task);
        when(iWelfareUserTaskService.getOne(any(LambdaQueryWrapper.class))).thenReturn(userTask);

        WelfareTaskReportBo bo = new WelfareTaskReportBo();
        bo.setTaskCode("FIRST_MALL_ORDER");
        welfareTaskService.report(100L, bo);

        verify(iWelfareUserTaskService, never()).updateById(any());
    }

    @Test(expected = BizException.class)
    public void should_rejectReport_when_alreadyCompleted() {
        WelfareTask task = buildTask(1L, "FIRST_MALL_ORDER");
        WelfareUserTask userTask = buildUserTask(10L, 100L, 1L, 2);
        when(iWelfareTaskService.getOne(any(LambdaQueryWrapper.class))).thenReturn(task);
        when(iWelfareUserTaskService.getOne(any(LambdaQueryWrapper.class))).thenReturn(userTask);

        WelfareTaskReportBo bo = new WelfareTaskReportBo();
        bo.setTaskCode("FIRST_MALL_ORDER");
        try {
            welfareTaskService.report(100L, bo);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_TASK_ALREADY_COMPLETED.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    @Test(expected = BizException.class)
    public void should_rejectReport_when_taskNotFound() {
        when(iWelfareTaskService.getOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        WelfareTaskReportBo bo = new WelfareTaskReportBo();
        bo.setTaskCode("UNKNOWN");
        try {
            welfareTaskService.report(100L, bo);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_TASK_NOT_FOUND.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    @Test
    public void should_claimReward_when_taskClaimable() {
        WelfareTask task = buildTask(1L, "首单任务");
        task.setRewardType(1);
        task.setRewardValue("50");
        when(iWelfareTaskService.getById(1L)).thenReturn(task);

        WelfareUserTask userTask = buildUserTask(10L, 100L, 1L, 1);
        when(iWelfareUserTaskService.getOne(any(LambdaQueryWrapper.class))).thenReturn(userTask);
        when(iWelfareUserTaskService.update(any())).thenReturn(true);

        WelfareTaskClaimBo bo = new WelfareTaskClaimBo();
        bo.setTaskId(1L);
        welfareTaskService.claim(100L, bo);

        verify(welfareRewardGranter).grant(eq(100L), eq(1), eq("50"),
                eq(WelfareRewardGranter.BIZ_TASK), eq(1L), anyString());
        verify(iWelfareUserTaskService).update(any());
    }

    @Test(expected = BizException.class)
    public void should_rejectClaim_when_taskNotFound() {
        when(iWelfareTaskService.getById(99L)).thenReturn(null);
        WelfareTaskClaimBo bo = new WelfareTaskClaimBo();
        bo.setTaskId(99L);
        try {
            welfareTaskService.claim(100L, bo);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_TASK_NOT_FOUND.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    @Test(expected = BizException.class)
    public void should_rejectDuplicateClaim_when_alreadyCompleted() {
        WelfareTask task = buildTask(1L, "首单任务");
        when(iWelfareTaskService.getById(1L)).thenReturn(task);

        WelfareUserTask userTask = buildUserTask(10L, 100L, 1L, 1);
        when(iWelfareUserTaskService.getOne(any(LambdaQueryWrapper.class))).thenReturn(userTask);
        when(iWelfareUserTaskService.update(any())).thenReturn(false);

        WelfareTaskClaimBo bo = new WelfareTaskClaimBo();
        bo.setTaskId(1L);
        try {
            welfareTaskService.claim(100L, bo);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_TASK_NOT_CLAIMABLE.getCode(), e.getErrorCode().getCode());
            verify(welfareRewardGranter, never()).grant(anyLong(), anyInt(), anyString(), anyInt(), anyLong(), anyString());
            throw e;
        }
    }

    @Test(expected = BizException.class)
    public void should_rejectClaim_when_taskNotClaimable() {
        WelfareTask task = buildTask(1L, "首单任务");
        when(iWelfareTaskService.getById(1L)).thenReturn(task);

        WelfareUserTask userTask = buildUserTask(10L, 100L, 1L, 0);
        when(iWelfareUserTaskService.getOne(any(LambdaQueryWrapper.class))).thenReturn(userTask);

        WelfareTaskClaimBo bo = new WelfareTaskClaimBo();
        bo.setTaskId(1L);
        try {
            welfareTaskService.claim(100L, bo);
        } catch (BizException e) {
            assertEquals(AppError.WELFARE_TASK_NOT_CLAIMABLE.getCode(), e.getErrorCode().getCode());
            throw e;
        }
    }

    private WelfareTask buildTask(Long id, String title) {
        WelfareTask task = new WelfareTask();
        task.setId(id);
        task.setTitle(title);
        task.setTaskCode(title);
        return task;
    }

    private WelfareUserTask buildUserTask(Long id, Long userId, Long taskId, int status) {
        WelfareUserTask userTask = new WelfareUserTask();
        userTask.setId(id);
        userTask.setUserId(userId);
        userTask.setTaskId(taskId);
        userTask.setStatus(status);
        userTask.setTaskDate(LocalDate.now());
        return userTask;
    }
}
