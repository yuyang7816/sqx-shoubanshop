package com.sqx.app.welfare.task.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.sqx.app.base.enums.AppError;
import com.sqx.app.base.messages.support.AppInboxNotifier;
import com.sqx.app.welfare.support.TurntableRewardParser;
import com.sqx.app.welfare.support.WelfareRewardGranter;
import com.sqx.app.welfare.task.db.service.IWelfareTaskService;
import com.sqx.app.welfare.task.db.service.IWelfareUserTaskService;
import com.sqx.app.welfare.task.domain.bo.WelfareTaskClaimBo;
import com.sqx.app.welfare.task.domain.bo.WelfareTaskListBo;
import com.sqx.app.welfare.task.domain.bo.WelfareTaskReportBo;
import com.sqx.app.welfare.task.domain.entity.WelfareTask;
import com.sqx.app.welfare.task.domain.entity.WelfareUserTask;
import com.sqx.app.welfare.task.domain.vo.WelfareTaskVo;
import com.sqx.app.welfare.task.service.WelfareTaskService;
import com.sqx.common.core.exception.BizException;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class WelfareTaskServiceImpl implements WelfareTaskService {

    private static final int STATUS_PENDING = 0;
    private static final int STATUS_CLAIMABLE = 1;
    private static final int STATUS_COMPLETED = 2;

    private static final int CATEGORY_SUPER = 1;
    private static final int CATEGORY_DAILY = 2;
    private static final int CATEGORY_WEEKLY = 3;

    private static final LocalDate PERMANENT_DATE = LocalDate.of(1970, 1, 1);

    @Resource
    private IWelfareTaskService iWelfareTaskService;
    @Resource
    private IWelfareUserTaskService iWelfareUserTaskService;
    @Resource
    private WelfareRewardGranter welfareRewardGranter;
    @Resource
    private AppInboxNotifier appInboxNotifier;

    @Override
    public List<WelfareTaskVo> list(Long userId, WelfareTaskListBo bo) {
        LambdaQueryWrapper<WelfareTask> wrapper = new LambdaQueryWrapper<WelfareTask>()
                .orderByAsc(WelfareTask::getCategory)
                .orderByAsc(WelfareTask::getSortOrder)
                .orderByAsc(WelfareTask::getId);
        if (bo != null && bo.getCategory() != null) {
            wrapper.eq(WelfareTask::getCategory, bo.getCategory());
        }
        List<WelfareTask> tasks = iWelfareTaskService.list(wrapper);
        if (tasks.isEmpty()) {
            return new ArrayList<>();
        }

        Map<Long, WelfareUserTask> userTaskMap = loadUserTaskMap(userId, tasks);
        Map<Integer, List<WelfareTask>> grouped = tasks.stream()
                .collect(Collectors.groupingBy(this::resolveCategory));

        List<WelfareTaskVo> result = new ArrayList<>();
        grouped.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> result.addAll(buildCategoryVos(entry.getValue(), userTaskMap, userId)));
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void claim(Long userId, WelfareTaskClaimBo bo) {
        WelfareTask task = iWelfareTaskService.getById(bo.getTaskId());
        if (task == null) {
            throw new BizException(AppError.WELFARE_TASK_NOT_FOUND);
        }
        assertTaskUnlocked(userId, task);
        WelfareUserTask userTask = getUserTask(userId, task);
        if (userTask == null) {
            throw new BizException(AppError.WELFARE_TASK_NOT_CLAIMABLE);
        }
        boolean updated = iWelfareUserTaskService.update(new LambdaUpdateWrapper<WelfareUserTask>()
                .eq(WelfareUserTask::getId, userTask.getId())
                .eq(WelfareUserTask::getUserId, userId)
                .eq(WelfareUserTask::getStatus, STATUS_CLAIMABLE)
                .set(WelfareUserTask::getStatus, STATUS_COMPLETED)
                .set(WelfareUserTask::getCompleteTime, LocalDateTime.now()));
        if (!updated) {
            throw new BizException(AppError.WELFARE_TASK_NOT_CLAIMABLE);
        }
        welfareRewardGranter.grant(userId, task.getRewardType(), task.getRewardValue(),
                WelfareRewardGranter.BIZ_TASK, task.getId(), "任务奖励：" + task.getTitle());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void report(Long userId, WelfareTaskReportBo bo) {
        WelfareTask task = iWelfareTaskService.getOne(new LambdaQueryWrapper<WelfareTask>()
                .eq(WelfareTask::getTaskCode, bo.getTaskCode()));
        if (task == null) {
            throw new BizException(AppError.WELFARE_TASK_NOT_FOUND);
        }
        assertTaskUnlocked(userId, task);

        LocalDate progressDate = resolveProgressDate(task);
        WelfareUserTask userTask = iWelfareUserTaskService.getOne(new LambdaQueryWrapper<WelfareUserTask>()
                .eq(WelfareUserTask::getUserId, userId)
                .eq(WelfareUserTask::getTaskId, task.getId())
                .eq(WelfareUserTask::getTaskDate, progressDate));
        if (userTask == null) {
            userTask = new WelfareUserTask();
            userTask.setUserId(userId);
            userTask.setTaskId(task.getId());
            userTask.setStatus(STATUS_CLAIMABLE);
            userTask.setTaskDate(progressDate);
            iWelfareUserTaskService.save(userTask);
            notifyTaskClaimable(userId, task);
            return;
        }
        if (Objects.equals(userTask.getStatus(), STATUS_COMPLETED)) {
            return;
        }
        if (Objects.equals(userTask.getStatus(), STATUS_CLAIMABLE)) {
            return;
        }
        userTask.setStatus(STATUS_CLAIMABLE);
        iWelfareUserTaskService.updateById(userTask);
        notifyTaskClaimable(userId, task);
    }

    private void notifyTaskClaimable(Long userId, WelfareTask task) {
        appInboxNotifier.notifyUser(
                userId,
                "福利任务可领取",
                String.format("任务「%s」已完成，奖励：%s，请前往福利中心领取。",
                        task.getTitle(), buildRewardLabel(task)),
                "/pages/index/welfare",
                task.getId());
    }

    private List<WelfareTaskVo> buildCategoryVos(List<WelfareTask> categoryTasks,
                                                 Map<Long, WelfareUserTask> userTaskMap,
                                                 Long userId) {
        List<WelfareTask> ordered = categoryTasks.stream()
                .sorted(Comparator.comparing(WelfareTask::getSortOrder, Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(WelfareTask::getId))
                .collect(Collectors.toList());

        List<WelfareTaskVo> vos = new ArrayList<>();
        boolean previousCompleted = true;
        for (WelfareTask task : ordered) {
            boolean unlocked = previousCompleted;
            WelfareTaskVo vo = toVo(task, unlocked, userTaskMap, userId);
            vos.add(vo);
            if (unlocked) {
                previousCompleted = isCompleted(task, userTaskMap);
            }
        }
        return vos;
    }

    private WelfareTaskVo toVo(WelfareTask task,
                               boolean unlocked,
                               Map<Long, WelfareUserTask> userTaskMap,
                               Long userId) {
        WelfareTaskVo vo = new WelfareTaskVo();
        BeanUtils.copyProperties(task, vo);
        vo.setLocked(!unlocked);
        vo.setRewardLabel(buildRewardLabel(task));

        if (!unlocked) {
            vo.setTitle("完成上阶段任务即可解锁");
            vo.setDescription(null);
            vo.setIconUrl(null);
            vo.setStatus(STATUS_PENDING);
            return vo;
        }

        WelfareUserTask userTask = userTaskMap.get(task.getId());
        if (userTask == null) {
            userTask = createPendingUserTask(userId, task);
            userTaskMap.put(task.getId(), userTask);
        }
        vo.setStatus(userTask.getStatus());
        vo.setCompleteTime(userTask.getCompleteTime());
        return vo;
    }

    private WelfareUserTask createPendingUserTask(Long userId, WelfareTask task) {
        WelfareUserTask userTask = new WelfareUserTask();
        userTask.setUserId(userId);
        userTask.setTaskId(task.getId());
        userTask.setStatus(STATUS_PENDING);
        userTask.setTaskDate(resolveProgressDate(task));
        iWelfareUserTaskService.save(userTask);
        return userTask;
    }

    private Map<Long, WelfareUserTask> loadUserTaskMap(Long userId, List<WelfareTask> tasks) {
        if (userId == null || tasks.isEmpty()) {
            return new HashMap<>();
        }
        List<Long> taskIds = tasks.stream().map(WelfareTask::getId).collect(Collectors.toList());
        List<WelfareUserTask> all = iWelfareUserTaskService.list(new LambdaQueryWrapper<WelfareUserTask>()
                .eq(WelfareUserTask::getUserId, userId)
                .in(WelfareUserTask::getTaskId, taskIds));

        Map<Long, WelfareUserTask> map = new HashMap<>();
        for (WelfareTask task : tasks) {
            LocalDate progressDate = resolveProgressDate(task);
            all.stream()
                    .filter(item -> Objects.equals(item.getTaskId(), task.getId())
                            && Objects.equals(item.getTaskDate(), progressDate))
                    .findFirst()
                    .ifPresent(item -> map.put(task.getId(), item));
        }
        return map;
    }

    private void assertTaskUnlocked(Long userId, WelfareTask task) {
        List<WelfareTask> sameCategory = iWelfareTaskService.list(new LambdaQueryWrapper<WelfareTask>()
                .eq(WelfareTask::getCategory, resolveCategory(task))
                .orderByAsc(WelfareTask::getSortOrder)
                .orderByAsc(WelfareTask::getId));
        Map<Long, WelfareUserTask> userTaskMap = loadUserTaskMap(userId, sameCategory);
        for (WelfareTask item : sameCategory) {
            if (Objects.equals(item.getId(), task.getId())) {
                break;
            }
            if (!isCompleted(item, userTaskMap)) {
                throw new BizException(AppError.WELFARE_TASK_LOCKED);
            }
        }
    }

    private boolean isCompleted(WelfareTask task, Map<Long, WelfareUserTask> userTaskMap) {
        WelfareUserTask userTask = userTaskMap.get(task.getId());
        return userTask != null && Objects.equals(userTask.getStatus(), STATUS_COMPLETED);
    }

    private WelfareUserTask getUserTask(Long userId, WelfareTask task) {
        return iWelfareUserTaskService.getOne(new LambdaQueryWrapper<WelfareUserTask>()
                .eq(WelfareUserTask::getUserId, userId)
                .eq(WelfareUserTask::getTaskId, task.getId())
                .eq(WelfareUserTask::getTaskDate, resolveProgressDate(task)));
    }

    private int resolveCategory(WelfareTask task) {
        return task.getCategory() == null ? CATEGORY_DAILY : task.getCategory();
    }

    private LocalDate resolveProgressDate(WelfareTask task) {
        int category = resolveCategory(task);
        if (category == CATEGORY_SUPER) {
            return PERMANENT_DATE;
        }
        if (category == CATEGORY_WEEKLY) {
            return LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        }
        return LocalDate.now();
    }

    private String buildRewardLabel(WelfareTask task) {
        if (task.getRewardType() == null) {
            return "";
        }
        switch (task.getRewardType()) {
            case WelfareRewardGranter.REWARD_PLUS_COIN:
                return task.getRewardValue() + " PLUS币";
            case WelfareRewardGranter.REWARD_TURNTABLE:
                TurntableRewardParser parsed = TurntableRewardParser.parse(task.getRewardValue());
                return TurntableRewardParser.label(parsed.getTurntableType(), parsed.getCount());
            case WelfareRewardGranter.REWARD_COUPON:
                return "优惠券";
            default:
                return task.getRewardValue();
        }
    }
}
