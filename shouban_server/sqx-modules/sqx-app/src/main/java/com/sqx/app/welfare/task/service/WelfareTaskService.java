package com.sqx.app.welfare.task.service;

import com.sqx.app.welfare.task.domain.bo.WelfareTaskClaimBo;
import com.sqx.app.welfare.task.domain.bo.WelfareTaskListBo;
import com.sqx.app.welfare.task.domain.bo.WelfareTaskReportBo;
import com.sqx.app.welfare.task.domain.vo.WelfareTaskVo;

import java.util.List;

public interface WelfareTaskService {

    List<WelfareTaskVo> list(Long userId, WelfareTaskListBo bo);

    void claim(Long userId, WelfareTaskClaimBo bo);

    void report(Long userId, WelfareTaskReportBo bo);
}
